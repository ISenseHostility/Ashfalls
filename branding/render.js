#!/usr/bin/env node
/*
 * Renders every branding image from the HTML sources in ./src.
 *
 *   node render.js            render everything
 *   node render.js header     render only outputs whose path contains "header"
 *   node render.js sprites    render a preview sheet of every sprite to build/
 *
 * Needs Playwright with Chromium: npm install && npx playwright install chromium
 */
const path = require('path');
const fs = require('fs');
const { chromium } = require('playwright');

const ROOT = __dirname;
const REPO = path.resolve(ROOT, '..');

const headers = [
  ['about', 'About', 'flakes'],
  ['features', 'Features', 'star'],
  ['storms', 'Three kinds of storm', 'cloud'],
  ['storm-day', 'How a storm goes', 'vane'],
  ['screenshots', 'Screenshots', 'painting'],
  ['blocks-and-items', 'Blocks and items', 'block'],
  ['recipes', 'Recipes', 'table'],
  ['installation', 'Installation', 'arrow'],
  ['supported-versions', 'Supported versions', 'calendar'],
  ['configuration', 'Configuration', 'gear'],
  ['commands', 'Commands', 'prompt'],
  ['compatibility', 'Compatibility', 'puzzle'],
  ['faq', 'FAQ', 'question'],
  ['building', 'Building from source', 'hammer'],
  ['support', 'Support', 'bubble'],
];

const VERSIONS = '1.20.1 · 1.21.1 · 26.x';
const badges = [
  ['github', 'platform', { platform: 'github' }],
  ['curseforge', 'platform', { platform: 'curseforge' }],
  ['fabric', 'loader', { loader: 'fabric' }],
  ['forge', 'loader', { loader: 'forge' }],
  ['neoforge', 'loader', { loader: 'neoforge' }],
  ['requires-fabric-api', 'requires', { caption: 'On Fabric, needs', name: 'Fabric API' }],
  ['minecraft-lts', 'minecraft', { caption: 'Minecraft LTS', versions: VERSIONS }],
  ['license-mit', 'license', { name: 'MIT' }],
];

// 64 px icons for the tables in the README and on the CurseForge page, straight from the in-game textures.
const TEXTURES = path.join(REPO, 'src/shared/resources/assets/ashfalls/textures');
const items = fs.readdirSync(path.join(TEXTURES, 'item')).filter((f) => f.endsWith('.png')).map((f) => f.slice(0, -4));
const PLASTER = ['ashen_plaster', ...['oak', 'spruce', 'dark_oak'].flatMap((w) => [`${w}_framed_ashen_plaster`, `${w}_braced_ashen_plaster`])];
const blocks = [
  ...['ash_block', 'ash_bricks', 'chiseled_ash_bricks', 'smoked_glass', ...PLASTER].map((b) => [b, { top: 'block/' + b }]),
];

const ASSETS = '../src/shared/resources/assets/ashfalls';
const jobs = [
  { page: 'icon.html', query: { scale: 16 }, out: 'icon.png' },
  { page: 'icon.html', query: { scale: 8 }, out: ASSETS + '/icon.png' },
  { page: 'icon.html', query: { scale: 8 }, out: '../src/forge/common/resources/ashfalls_logo.png' },
  { page: 'logo.html', out: 'logo.png' },
  { page: 'banner.html', out: 'banner.png' },
  { page: 'storms.html', out: 'storms.png' },
  { page: 'storm-day.html', out: 'storm-day.png' },
  { page: 'footer.html', out: 'footer.png' },
  ...headers.map(([file, title, icon]) => ({ page: 'header.html', query: { title, icon }, out: `headers/${file}.png` })),
  ...badges.map(([file, kind, q]) => ({ page: 'badge.html', query: { kind, ...q }, out: `badges/${file}.png` })),
  ...items.map((item) => ({ page: 'item.html', query: { texture: 'item/' + item }, out: `items/${item}.png` })),
  ...blocks.map(([block, q]) => ({ page: 'block.html', query: q, out: `items/${block}.png` })),
];

(async () => {
  const filter = process.argv[2];
  const todo = filter === 'sprites'
    ? [{ page: 'sprites.html', out: 'build/sprites.png' }]
    : jobs.filter((j) => !filter || j.out.includes(filter));
  // File access lets the pages read the mod's own textures from src/shared.
  const browser = await chromium.launch({ args: ['--allow-file-access-from-files'] });
  const queue = [...todo];
  let failed = false;
  // A few pages at a time, so a full render takes seconds.
  await Promise.all(Array.from({ length: Math.min(4, queue.length) }, async () => {
    const page = await browser.newPage({ viewport: { width: 2000, height: 1200 }, deviceScaleFactor: 1 });
    let error = null;
    page.on('pageerror', (e) => { error = e.message; });
    page.on('console', (m) => { if (m.type() === 'error') error = m.text(); });
    for (let job; (job = queue.shift());) {
      error = null;
      const url = new URL('file://' + path.join(ROOT, 'src', job.page));
      for (const [k, v] of Object.entries(job.query || {})) url.searchParams.set(k, v);
      const out = path.resolve(ROOT, job.out);
      try {
        await page.goto(url.href);
        await page.waitForSelector('body[data-ready="1"]', { timeout: 8000 });
        fs.mkdirSync(path.dirname(out), { recursive: true });
        await page.locator('#art').screenshot({ path: out, omitBackground: true });
      } catch (e) {
        error = error || e.message;
      }
      if (error) { failed = true; console.error('FAILED', path.relative(REPO, out), '-', error); } else console.log('rendered', path.relative(REPO, out));
    }
  }));
  await browser.close();
  if (failed) process.exit(1);
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
