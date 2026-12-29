/*
 * Ashfalls: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#181013',        // outlines

    // The storm sky: charcoal overhead, rust near the horizon.
    r0: '#1a1214',
    r1: '#241819',
    r2: '#33221f',
    r3: '#472d27',
    r4: '#5b3a30',
    r5: '#744a3a',
    r6: '#915f48',
    r7: '#ae7a5b',
    r8: '#c99873',

    // Ash, from soot to fresh fall.
    a0: '#231e20',
    a1: '#332d2f',
    a2: '#474042',
    a3: '#5f5759',
    a4: '#7a7172',
    a5: '#978d8c',
    a6: '#b7ada9',
    a7: '#d3cac4',
    a8: '#ece5de',
    a9: '#ffffff',

    white: '#ffffff',

    ember: '#f0632e',
    emberLight: '#ff9a66',
    emberDark: '#a93a1e',
    emberDeep: '#64241a',

    lamp: '#ffc25c',
    lampLight: '#ffe3a0',
    lampCore: '#fff7dc',
    lampDark: '#c97f2c',
    lampDeep: '#8a4f22',

    sun: '#d9472c',
    sunLight: '#f5764a',
    sunDark: '#a5332a',

    plaster: '#cfc4b6',
    plasterLight: '#e4dbce',
    plasterDark: '#a99d92',

    wood: '#7d4f30',
    woodLight: '#a06c42',
    woodDark: '#54331f',
    woodDeep: '#352014',
    roof: '#4b3230',
    roofLight: '#64433d',
    roofDark: '#352223',

    iron: '#5c5a66',
    ironLight: '#86838f',
    ironDark: '#3b3944',

    wheat: '#dfae3e',
    wheatLight: '#f7d774',
    wheatDark: '#a87626',
    stem: '#7f8a35',
    withered: '#927a63',
    witheredDark: '#604d41',

    soil: '#54352a',
    soilDark: '#3a241f',
    soilDeep: '#261817',

    grass: '#5d7a3a',
    grassLight: '#7f9c4c',
    grassDark: '#40562b',
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  function rect(ctx, x, y, w, h, color) {
    ctx.fillStyle = color;
    ctx.fillRect(x, y, w, h);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  /** Shades a hex colour by factor `f` (below 1 darkens, above 1 lightens). */
  function shade(hex, f) {
    return '#' + [0, 2, 4].map((i) => Math.max(0, Math.min(255,
      Math.round(parseInt(hex.slice(1 + i, 3 + i), 16) * f))).toString(16).padStart(2, '0')).join('');
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask, squash = 1) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, (y + 0.5 - cy) / squash) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
      [...r].forEach((ch) => {
        if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
      });
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  /** Stacks sprites into one: each part is [sprite, x, y]; later parts sit on top. */
  function compose(w, h, parts) {
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    parts.forEach(([spr, ox, oy]) => spr.data.forEach((row, j) => row.forEach((c, i) => {
      const X = ox + i, Y = oy + j;
      if (c && X >= 0 && Y >= 0 && X < w && Y < h) data[Y][X] = c;
    })));
    return { w, h, data };
  }

  /** Adds a one-pixel outline around every opaque pixel (the sprite grows by 2). */
  function outline(spr, color = C.ink) {
    const at = (x, y) => (x >= 0 && y >= 0 && x < spr.w && y < spr.h ? spr.data[y][x] : null);
    const data = [];
    for (let y = -1; y <= spr.h; y++) {
      const row = [];
      for (let x = -1; x <= spr.w; x++) {
        const c = at(x, y);
        row.push(c || (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1) ? color : null));
      }
      data.push(row);
    }
    return { w: spr.w + 2, h: spr.h + 2, data };
  }

  /** Draws a sprite onto its own canvas, scaled by `s`. */
  function spriteCanvas(spr, s) {
    const c = canvas(spr.w, spr.h);
    draw(c.getContext('2d'), spr, 0, 0);
    return scaled(c, s);
  }

  // ------------------------------------------------------------- textures
  /** The mod's own textures, relative to the pages in branding/src. */
  const TEX = '../../src/shared/resources/assets/ashfalls/textures/';

  /**
   * Loads one of the mod's textures (e.g. 'item/ash_pile') as a sprite.
   * Needs Chromium started with --allow-file-access-from-files (render.js does).
   */
  function texture(name) {
    return new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => {
        const c = canvas(img.width, img.height);
        const ctx = c.getContext('2d');
        ctx.drawImage(img, 0, 0);
        const d = ctx.getImageData(0, 0, img.width, img.height).data;
        const data = [];
        for (let y = 0; y < img.height; y++) {
          const row = [];
          for (let x = 0; x < img.width; x++) {
            const i = (y * img.width + x) * 4;
            row.push(d[i + 3] < 128 ? null : '#' + [d[i], d[i + 1], d[i + 2]].map((v) => v.toString(16).padStart(2, '0')).join(''));
          }
          data.push(row);
        }
        resolve({ w: img.width, h: img.height, data });
      };
      img.onerror = () => reject(new Error('missing texture ' + name));
      img.src = TEX + name + '.png';
    });
  }

  /** Loads several textures at once: resolves to { name: sprite }. */
  function textures(names) {
    return Promise.all(names.map(texture)).then((list) => Object.fromEntries(names.map((n, i) => [n, list[i]])));
  }

  /** Mixes two hex colours: 0 gives `a`, 1 gives `b`. */
  function mix(a, b, t) {
    return '#' + [1, 3, 5].map((i) => Math.round(parseInt(a.slice(i, i + 2), 16) * (1 - t) + parseInt(b.slice(i, i + 2), 16) * t)
      .toString(16).padStart(2, '0')).join('');
  }

  /**
   * A sprite from an ASCII map of materials: each character names a material
   * ({ fill, light, dark }). Pixels on the top or left edge of the shape get the
   * light shade, on the bottom or right edge the dark shade, and the shape gets
   * a one-pixel outline (so the sprite grows by 2). `flat` lists characters that
   * keep their fill colour wherever they are (for hand-placed details).
   */
  function shaded(rows, mats, opts = {}) {
    const h = rows.length, w = rows[0].length;
    rows.forEach((r, i) => { if (r.length !== w) throw new Error(`row ${i} is ${r.length} wide, expected ${w}`); });
    const at = (x, y) => (x >= 0 && y >= 0 && x < w && y < h && rows[y][x] !== '.' ? rows[y][x] : null);
    const flat = opts.flat || '';
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        const ch = at(x, y);
        let c = null;
        if (ch) {
          const m = mats[ch];
          if (!m) throw new Error(`no material for '${ch}'`);
          if (flat.includes(ch)) c = m.fill;
          else if (!at(x, y - 1) || !at(x - 1, y)) c = m.light || m.fill;
          else if (!at(x, y + 1) || !at(x + 1, y)) c = m.dark || m.fill;
          else c = m.fill;
        } else if (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1)) {
          c = opts.outline === undefined ? C.ink : opts.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.lamp, light: C.lampLight, dark: C.lampDark, outline: C.ink });

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.a8, light: C.a9, dark: C.a5, outline: C.ink });

  S.gear = (d = 13, turned = 0) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8 - turned;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.ember, light: C.emberLight, dark: C.emberDark, outline: C.ink });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.lamp, light: C.lampLight, dark: C.lampDark, outline: C.ink });

  S.bubble = (typed = 3) => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [4, 5], [5, 5], [7, 4], [8, 4], [7, 5], [8, 5], [10, 4], [11, 4], [10, 5], [11, 5]].slice(0, typed * 4);
    return bevel(15, 12, inside, {
      fill: C.a8, light: C.a9, dark: C.a5, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.r2 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.a5, light: '#a1958a', dark: C.a3, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: C.woodLight, dark: C.woodDark, outline: C.ink });
    return compose(head.w, head.h + handle.h - 1, [[handle, 5, head.h - 1], [head, 0, 0]]);
  };

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.ember, light: C.emberLight, dark: C.emberDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.a8, light: C.a9, dark: C.a5, outline: C.ink });

  S.next = () => mask([
    '....#...',
    '....##..',
    '#######.',
    '########',
    '#######.',
    '....##..',
    '....#...',
  ], { fill: C.a8, light: C.a9, dark: C.a5, outline: C.ink });

  S.craftingTable = () => sprite([
    'oooooooooooooooo',
    'oTtTtTtTTtTtTtTo',
    'otDtttDttttDtttO',
    'oTDDDDDDDDDDDDTo',
    'otttDtttDtttDtto',
    'oDDDDDDDDDDDDDDo',
    'oWwwwwwwWwwwwwwo',
    'oWwsswwwWwwhhwwo',
    'oWwsSswwWwwhHwwo',
    'oWwwsSswWwwlhwwo',
    'oWwwwsSwWwwlwwwo',
    'oWwwwwswWwwlwwwo',
    'oWwwwwwwWwwlwwwo',
    'oWwwwwwwWwwwwwwo',
    'oWWWWWWWWWWWWWWo',
    'oooooooooooooooo',
  ], {
    o: C.ink, O: C.ink, T: '#d8a86a', t: '#c08550', D: C.woodDark,
    W: C.woodDark, w: C.wood, s: C.a5, S: '#b8aea2', h: C.a4, H: C.a5, l: C.woodLight,
  });

  /** A small lantern: iron cap and base around a warm glow. */
  S.lantern = (lit = true) => sprite(breathe([
    '...ooo...',
    '...o.o...',
    '..ooooo..',
    '.olmmmdo.',
    'ommmmmmmo',
    'olyhhhydo',
    'olhwwhhdo',
    'olhwwhhdo',
    'olyhhhydo',
    'ommmmmmmo',
    '.ooooooo.',
  ], lit ? flicker() : 0, 'yhw'), {
    o: C.ink, l: C.ironLight, m: C.iron, d: C.ironDark,
    y: lit ? C.lamp : C.a3, h: lit ? C.lampLight : C.a4, w: lit ? C.lampCore : C.a5,
  });

  /** One ash flake; `n` picks the shape. */
  S.flake = (n = 0) => sprite([
    ['.ab', 'aab', 'bc.'],
    ['ab', 'bc'],
    ['.a.', 'abb', '.bc'],
    ['a'],
  ][n % 4], { a: C.a8, b: C.a6, c: C.a4 });

  /** A heap of ash. */
  S.pile = () => shaded([
    '......##......',
    '....######....',
    '...########...',
    '..###s######..',
    '.########s###.',
    '###s##########',
    '######s####s##',
  ], { '#': { fill: C.a6, light: C.a8, dark: C.a4 }, s: { fill: C.a5 } }, { flat: 's' });

  /** An ash storm cloud with flakes coming down, for the storm section. */
  S.cloud = () => {
    const body = shaded([
      '.....####......',
      '...########....',
      '..##########.#.',
      '.##############',
      '###############',
      '.#############.',
    ], { '#': { fill: C.a4, light: C.a6, dark: C.a3 } });
    const fallen = Math.round(6 * loop(2)), fall = (y) => 8 + (y - 8 + fallen) % 6;
    return compose(17, 14, [[S.flake(1), 3, fall(9)], [S.flake(3), 7, fall(10)], [S.flake(1), 10, fall(11)], [S.flake(3), 13, fall(9)], [S.flake(3), 5, fall(13)], [body, 0, 0]]);
  };

  /** A shovel, for clearing ash. */
  S.shovel = () => sprite([
    '..........ooo.',
    '.........owWwo',
    '.........oWwwo',
    '........oWwoo.',
    '.......oWwo...',
    '......oWwo....',
    '.....oWwo.....',
    '..oooWwo......',
    '.ollmWo.......',
    'ollmmmo.......',
    'olmmmdo.......',
    'ommmddo.......',
    'ommddo........',
    '.oooo.........',
  ], { o: C.ink, w: C.wood, W: C.woodLight, l: '#c5ccd6', m: '#8d95a3', d: '#626976' });

  /** A dirt-grey raindrop, because rain washes ash away. */
  S.drop = () => mask([
    '...#...',
    '..###..',
    '..###..',
    '.#####.',
    '#######',
    '#######',
    '.#####.',
  ], { fill: '#6f97b5', light: '#a9cbe0', dark: '#4b6d8c', outline: C.ink });

  /** An ear of ripe wheat, `h` pixels tall. */
  S.wheat = (h = 13, dead = false, bend = 0) => {
    const g = dead ? [C.withered, C.a5, C.witheredDark, C.witheredDark] : [C.wheat, C.wheatLight, C.wheatDark, C.stem];
    const rows = [];
    for (let j = 0; j < h; j++) {
      if (j === 0) rows.push('..l..');
      else if (j < h * 0.55) rows.push(j % 2 ? 'l.f.d' : '.lfd.');
      else rows.push(j === h - 2 && !dead ? '.ss..' : '..s..');
    }
    const lean = rows.map((row, j) => (!bend ? row : j < h * 0.6 ? (bend > 0 ? '.' + row.slice(0, -1) : row.slice(1) + '.') : row));
    return outline(sprite(lean, { f: g[0], l: g[1], d: g[2], s: g[3] }));
  };

  /** A terminal prompt, for the commands. */
  S.prompt = (cursor = true) => {
    const box = bevel(15, 11, (x, y) => !((x === 0 || x === 14) && (y === 0 || y === 10)), {
      fill: C.a1, light: C.a5, dark: C.a2, outline: C.ink,
      paint: (x, y, c) => {
        const on = [[3, 3], [4, 4], [5, 5], [4, 6], [3, 7]].some(([a, b]) => a === x && b === y);
        return on ? C.ember : (cursor && y === 7 && x > 6 && x < 11 ? C.a8 : (c === C.a5 || c === C.a2 ? null : C.a1));
      },
    });
    return box;
  };

  /** A calendar page with a tick, for the supported versions. */
  S.calendar = (ticked = 14) => sprite([
    '..oo.....oo..',
    '.oeeo...oeeo.',
    'oEEEEEEEEEEEo',
    'oeeeeeeeeeeeo',
    'owwwwwwwwwwwo',
    'owwwwwwwwggwo',
    'owwwwwwwggwwo',
    'owggwwwggwwdo',
    'owwggwggwwwdo',
    'owwwgggwwwwdo',
    'owwwwgwwwwwdo',
    'owddddddddddo',
    '.ooooooooooo.',
  ].map((row) => [...row].map((ch, x) => (ch === 'g' && x - 2 >= ticked ? 'w' : ch)).join('')), { o: C.ink, E: C.emberLight, e: C.ember, w: C.a8, d: C.a6, g: '#4d8a3c' });

  /** A framed picture of a volcano, for the screenshots. */
  S.painting = () => sprite([
    'oooooooooooooooo',
    'oLLLLLLLLLLLLLWo',
    'oLooooooooooooWo',
    'oLodddddddsddoWo',
    'oLoddddddsssdoWo',
    'oLodddeddddsdoWo',
    'oLoddmemddddroWo',
    'oLodmmemmdrrroWo',
    'oLommmemmmrrroWo',
    'oLoaaaaaaaaaaoWo',
    'oLoaAAaaAAAaaoWo',
    'oLooooooooooooWo',
    'oWWWWWWWWWWWWWWo',
    'oooooooooooooooo',
  ], { o: C.ink, L: C.woodLight, W: C.woodDark, d: C.r4, r: C.r6, s: C.sunLight, m: C.r1, e: C.ember, a: C.a8, A: C.a6 });

  /** A signed sheet, for the license. */
  S.scroll = () => sprite([
    '.oooooooooooo.',
    'oBwwwwwwwwwwBo',
    'owwwwwwwwwwwdo',
    'owwkkkwkkkkwdo',
    'owwwwwwwwwwwdo',
    'owwkkkkkwkkwdo',
    'owwwwwwwwwwwdo',
    'owwkkwkkkkkwdo',
    'owwwwwwwwwwwdo',
    'owwkkkwwweewdo',
    'owwwwwwwweewdo',
    'oBddddddddddBo',
    '.oooooooooooo.',
  ], { o: C.ink, B: C.a6, w: C.a8, d: C.a6, k: C.a4, e: C.ember });

  /** A shaded cube seen from the corner, for the block section. */
  S.block = () => {
    const rows = [];
    const n = 15;
    for (let y = 0; y < 15; y++) {
      let r = '';
      for (let x = 0; x < n; x++) {
        const d = Math.abs(x - 7);
        const top = y >= Math.ceil(d / 2) && y <= 7 - Math.floor(d / 2) + 0;
        const side = y > 7 - Math.floor(d / 2) && y <= 14 - Math.floor(d / 2);
        r += top ? 't' : side ? (x < 7 ? 'l' : 'r') : '.';
      }
      rows.push(r);
    }
    const spr = sprite(rows, { t: C.a7, l: C.a5, r: C.a4 });
    // Mortar lines, so that it reads as ash bricks.
    spr.data.forEach((row, y) => row.forEach((c, x) => {
      const k = y - (7 - Math.floor(Math.abs(x - 7) / 2));
      if (c === C.a5 && (k === 4 || (k < 4 ? x === 3 : x === 5))) row[x] = C.a3;
      if (c === C.a4 && (k === 4 || (k < 4 ? x === 11 : x === 9))) row[x] = C.a2;
    }));
    return outline(spr);
  };

  // ------------------------------------------------------------- movement
  /** Where the loop is: frame `at` of `frames`. `show` sets it and everything that moves reads it. A PNG is frame 0. */
  const clock = { at: 0, frames: 24 };

  /** A sine wave from -1 to 1 that fits `times` whole periods into 24 frames. It is 0 on the first frame. */
  function sway(times = 1) {
    return Math.sin(2 * Math.PI * clock.at * times / 24);
  }

  /** How far (0..1) something is on its way that starts over `times` times per loop. It is `phase` on the first frame. */
  function loop(times = 1, phase = 0) {
    return ((clock.at * times / clock.frames + phase) % 1 + 1) % 1;
  }

  /** A flame that breathes: -1 low, 0 as on the PNG, 1 high. */
  function flicker() {
    return Math.round(0.9 * sway() + 0.9 * sway(3));
  }

  /** A shine that sweeps over a sprite once per loop, from the top left. `t` is how far it is. */
  function glint(spr, t = loop(), color = '#ffffff', keep = C.ink) {
    const at = Math.round(t * 2.2 * (spr.w + spr.h)) - 3;
    return { w: spr.w, h: spr.h, data: spr.data.map((row, y) => row.map((c, x) => (
      c && c !== keep && at > 0 && x + y >= at && x + y < at + 3 ? mix(c, color, x + y === at + 1 ? 0.6 : 0.3) : c))) };
  }

  /** Turns a sprite around its upright axis: 1 is as drawn, 0 is seen from the side, -1 is mirrored. Only the top `rows` turn. */
  function turn(spr, k, rows = spr.h) {
    const mid = (spr.w - 1) / 2, wide = Math.max(0.12, Math.abs(k)) * (k < 0 ? -1 : 1);
    return { w: spr.w, h: spr.h, data: spr.data.map((row, y) => row.map((c, x) => {
      if (y >= rows) return c;
      const from = Math.round(mid + (x - mid) / wide);
      return from >= 0 && from < spr.w ? row[from] : null;
    })) };
  }

  /** Paints the art `scale` times as big into `into`, and lets the renderer ask for every other frame of the loop. */
  function show(w, h, scale, paint, frames = 1, into = document.getElementById('art')) {
    const big = canvas(w * scale, h * scale), out = big.getContext('2d');
    out.imageSmoothingEnabled = false;
    into.prepend(big);
    global.FRAMES = frames;
    global.renderFrame = (at) => {
      clock.at = at;
      clock.frames = frames;
      const art = canvas(w, h);
      paint(art.getContext('2d', { willReadFrequently: true }));
      out.clearRect(0, 0, big.width, big.height);
      out.drawImage(art, 0, 0, big.width, big.height);
    };
    global.renderFrame(0);
    ready();
  }

  // ------------------------------------------------------------- scenery
  /** Blocky heightmap: steps of random width, flat across `flats` ([x0, x1, y]). */
  function heights(w, seed, base, spread, step, flats = []) {
    const rand = rng(seed), h = [];
    let cur = base, run = 0;
    for (let x = 0; x < w; x++) {
      const flat = flats.find(([a, b]) => x >= a && x <= b);
      if (flat) { cur = flat[2]; run = 0; } else if (run-- <= 0) {
        cur = Math.max(base - spread, Math.min(base + spread, cur + Math.round((rand() - 0.5) * 2 * step)));
        run = 2 + Math.floor(rand() * 6);
      }
      h.push(cur);
    }
    return h;
  }

  /**
   * Rock texture: sprinkles darker and lighter specks over whatever is there,
   * where `mask` allows. `cols` are [dark, light].
   */
  function grain(ctx, x0, y0, w, h, seed, density, cols, mask) {
    const rand = rng(seed);
    for (let y = y0; y < y0 + h; y++) {
      for (let x = x0; x < x0 + w; x++) {
        const r = rand();
        if (r >= density || (mask && !mask(x, y))) continue;
        px(ctx, x, y, r < density * 0.6 ? cols[0] : cols[1]);
      }
    }
  }

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outlineColor, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outlineColor);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }


  /** Blends everything inside a rectangle towards a colour, like fog in front of it. `t` may depend on (x, y). */
  function haze(ctx, x0, y0, w, h, color, t, mask) {
    const img = ctx.getImageData(x0, y0, w, h), d = img.data;
    const to = [1, 3, 5].map((i) => parseInt(color.slice(i, i + 2), 16));
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        const i = (y * w + x) * 4;
        if (!d[i + 3] || (mask && !mask(x0 + x, y0 + y))) continue;
        const f = typeof t === 'function' ? t(x0 + x, y0 + y) : t;
        for (let k = 0; k < 3; k++) d[i + k] = Math.round(d[i + k] * (1 - f) + to[k] * f);
      }
    }
    ctx.putImageData(img, x0, y0);
  }

  /**
   * Falling ash: a few big flakes, more small ones. `mask` keeps them away from text, `blow` moves them [right, down].
   * They fall `fall` pixels per frame and drift `wind` pixels to the right. Each one goes back up at a moment of its own,
   * so the loop has no seam.
   */
  function flakes(ctx, x0, y0, w, h, seed, count, mask, cols = [C.a8, C.a6, C.a5], { fall = 0.4, wind = 0, blow: [right, down] = [0, 0] } = {}) {
    const rand = rng(seed), when = rng(seed + 501);
    for (let k = 0; k < count; k++) {
      const left = Math.floor(rand() * w), top = Math.floor(rand() * h), size = rand(), tone = rand();
      const turnsAt = 1 + Math.floor(when() * clock.frames), age = clock.at - (clock.at >= turnsAt ? clock.frames : 0), speed = 0.7 + 0.6 * size;
      const x = x0 + (left + right + Math.round(age * wind * speed) + 9 * w) % w, y = y0 + (top + down + Math.round(age * fall * speed) + 9 * h) % h;
      if (mask && (!mask(x, y) || !mask(x + 2, y + 2))) continue;
      const c = tone < 0.35 ? cols[0] : tone < 0.7 ? cols[1] : cols[2];
      px(ctx, x, y, c);
      if (size > 0.62) px(ctx, x + 1, y, shade(c, 0.86));
      if (size > 0.8) { px(ctx, x, y + 1, shade(c, 0.86)); px(ctx, x + 1, y + 1, shade(c, 0.68)); }
      if (size > 0.93) px(ctx, x - 1, y + 1, shade(c, 0.75));
    }
  }

  /** A far-off ridge line, lit a little along the top. */
  function ridge(ctx, x0, x1, base, tops, fill, light, mask) {
    for (let x = x0; x < x1; x++) {
      const top = tops[x];
      for (let y = top; y < base; y++) if (!mask || mask(x, y)) px(ctx, x, y, y === top && light ? light : fill);
    }
  }

  /** The volcano beyond the horizon that all the ash blows in from. */
  function volcano(ctx, cx, base, height, half, mask, cols = { fill: '#2a1b1d', light: '#4d302b', dark: '#1d1316' }) {
    const rand = rng(cx * 7 + height), top = base - height;
    for (let y = top; y < base; y++) {
      const t = (y - top) / height;
      const w = 3 + (half - 3) * (0.72 * t + 0.28 * t * t);
      const jl = Math.round((rand() - 0.5) * 1.6), jr = Math.round((rand() - 0.5) * 1.6);
      const l = Math.round(cx - w) + jl, r = Math.round(cx + w) + jr;
      for (let x = l; x <= r; x++) {
        if (mask && !mask(x, y)) continue;
        const u = (x - l) / Math.max(1, r - l);
        px(ctx, x, y, dither(x, y, Math.max(0, Math.min(1, (u - 0.25) * 1.6)), cols.light, u > 0.72 ? cols.dark : cols.fill));
      }
    }
    // The crater glows, and a thin run of lava finds its way down.
    for (let x = cx - 3; x <= cx + 3; x++) px(ctx, x, top, Math.abs(x - cx) < 2 ? C.lamp : C.ember);
    for (let x = cx - 2; x <= cx + 2; x++) px(ctx, x, top + 1, Math.abs(x - cx) < 1 ? C.lamp : C.ember);
    let lx = cx;
    for (let y = top + 2; y < top + height * 0.62; y++) {
      if (rand() < 0.45) lx += rand() < 0.62 ? 1 : -1;
      // Fresh lava comes down in gushes
      const gush = [loop(2) * 26 - 3, loop(2) * 26 - 16].some((at) => at > -3 && y - top - 2 >= at && y - top - 2 < at + 3);
      px(ctx, lx, y, gush ? (y < top + height * 0.3 ? C.lamp : C.ember) : y < top + height * 0.3 ? C.ember : C.emberDark);
    }
    // Sparks fly out of the crater and fall back. None are in the air on the first frame.
    [[-0.9, 0.05], [0.7, 0.2], [-0.4, 0.38], [1.1, 0.52], [0.3, 0.68]].forEach(([dir, from]) => {
      const t = (loop() - from) / 0.3;
      if (t <= 0 || t >= 1) return;
      const x = Math.round(cx + dir * 11 * t), y = Math.round(top - 1 - 34 * t * (0.75 - t));
      if (!mask || mask(x, y)) px(ctx, x, y, t < 0.4 ? C.lampLight : t < 0.75 ? C.emberLight : C.ember);
    });
  }

  /** A plume of ash: puffs from (x0, y0) drifting to (x1, y1), growing on the way. */
  function plume(ctx, x0, y0, x1, y1, r0, r1, seed, mask, cols = [C.a1, C.a2, C.a3, C.a4], drift = 4) {
    const rand = rng(seed), n = Math.ceil(Math.hypot(x1 - x0, y1 - y0) / 2.4);
    const rough = Array.from({ length: n + 1 + drift }, () => [rand(), rand(), rand()]);
    const puffs = [];
    // In one loop every puff takes over the place of the one `drift` further on. New ones swell up at the source.
    for (let k = -drift; k <= n; k++) {
      const at = k + drift * clock.at / clock.frames;
      if (at <= -1 || at >= n + 1) continue;
      const i = Math.max(0, Math.floor(at)), part = Math.max(0, at - i), swell = Math.min(1, at + 1, n + 1 - at);
      const [a, b, size] = rough[i].map((v, j) => v + ((rough[i + 1] || rough[i])[j] - v) * part);
      const t = Math.max(0, Math.min(1, at / n)), bend = 1 - (1 - t) ** 2.2;
      const r = r0 + (r1 - r0) * t ** 0.8;
      puffs.push([x0 + (x1 - x0) * t + (a - 0.5) * r * 0.9, y0 + (y1 - y0) * bend + (b - 0.5) * r * 0.7, r * (0.75 + size * 0.45) * swell, t]);
    }
    const lo = Math.floor(Math.min(x0, x1) - r1 * 1.5), hi = Math.ceil(Math.max(x0, x1) + r1 * 1.5);
    const up = Math.floor(Math.min(y0, y1) - r1 * 1.5), down = Math.ceil(Math.max(y0, y1) + r1 * 1.5);
    for (let y = up; y <= down; y++) {
      for (let x = lo; x <= hi; x++) {
        if (mask && !mask(x, y)) continue;
        let best = null;
        for (const [cx, cy, r, t] of puffs) {
          const dx = (x + 0.5 - cx) / r, dy = (y + 0.5 - cy) / r, d = dx * dx + dy * dy;
          if (d <= 1) { const z = Math.sqrt(1 - d); if (!best || z * r > best.z) best = { z: z * r, l: -dx * 0.45 - dy * 0.8 + z * 0.35, t }; }
        }
        if (!best) continue;
        if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < Math.max(0, (best.t - 0.55) / 0.45) * 0.95) continue; // thins out downwind
        const f = Math.max(0, Math.min(0.999, best.l * 0.62 + 0.36)) * (cols.length - 1), i = Math.floor(f);
        px(ctx, x, y, dither(x, y, f - i, cols[i], cols[i + 1]));
      }
    }
  }

  /** The dim red sun, with a halo in the haze. */
  function sun(ctx, cx, cy, r, mask, halo = [C.r4, '#74392c', '#8f4530']) {
    glow(ctx, cx, cy, r * 2.5 + 0.8 * sway(), halo, mask);
    for (let y = Math.floor(cy - r); y <= cy + r; y++) {
      for (let x = Math.floor(cx - r); x <= cx + r; x++) {
        const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy);
        if (d > r || (mask && !mask(x, y))) continue;
        const up = (x + 0.5 - cx) + (y + 0.5 - cy);
        px(ctx, x, y, d > r - 1.1 ? (up < 0 ? C.sunLight : C.sunDark) : dither(x, y, Math.max(0, Math.min(1, (up + r) / (2.4 * r))), C.sunLight, C.sun));
      }
    }
  }

  /** Ground buried in ash: pale on top, then grey, then the soil it covers. `depth` is how thick the ash lies. */
  function ashGround(ctx, x0, x1, h, floor, depth, mask, light) {
    for (let x = x0; x < x1; x++) {
      const d = typeof depth === 'function' ? depth(x) : depth, top = floor[x] - d;
      for (let y = top; y < h; y++) {
        if (mask && !mask(x, y)) continue;
        const k = y - top;
        let c;
        if (k < d) c = k === 0 ? C.a7 : (k === 1 && d > 2 ? dither(x, y, 0.45, C.a7, C.a6) : dither(x, y, Math.min(1, k / (d + 1)), C.a6, C.a4));
        else c = k === d ? C.soil : (k < d + 3 ? dither(x, y, 0.5, C.soilDark, C.soil) : (k < d + 5 ? C.soilDark : C.soilDeep));
        if (light) c = light(x, y, c, k) || c;
        px(ctx, x, y, c);
      }
    }
  }

  /**
   * A timber-framed cottage, gable to the front, 33 wide and 34 tall, standing
   * on `ground` with its left eave at `x`. `ash` is how deep it lies on the roof.
   */
  function cottage(ctx, x, ground, opts = {}) {
    const ash = opts.ash ?? 0, lit = opts.lit ?? true, mid = 16, wall = 13;
    const p = (i, j, c) => px(ctx, x + i, ground - j, c); // j counts up from the ground
    // Walls: ash bricks below, plaster and timber above.
    for (let j = 1; j <= wall; j++) {
      for (let i = 4; i <= 28; i++) {
        let c;
        if (j <= 3) c = j === 2 && (i % 6 === 0) ? C.a1 : j !== 2 && (i % 6 === 3) ? C.a1 : (j === 3 ? C.a4 : C.a3);
        else c = i > 23 ? C.plasterDark : (j === wall ? C.plasterDark : ((i * 5 + j * 3) % 13 === 0 ? C.plasterLight : C.plaster));
        p(i, j, c);
      }
    }
    // The gable above them.
    for (let j = wall + 1; j <= wall + 13; j++) {
      const half = wall + 13 - j;
      for (let i = mid - half; i <= mid + half; i++) p(i, j, (i * 7 + j * 5) % 11 === 0 ? C.plasterDark : (i > mid + half - 3 ? C.plasterDark : C.plaster));
    }
    // Timber frame.
    const beam = (pts) => pts.forEach(([i, j], k) => p(i, j, k % 3 ? C.woodDark : C.wood));
    for (let j = 4; j <= wall; j++) for (const i of [4, 14, 28]) { p(i, j, C.wood); p(i + (i === 28 ? -1 : 1), j, C.woodDark); }
    for (let i = 3; i <= 29; i++) { p(i, wall + 1, C.wood); p(i, wall, C.woodDark); }
    beam(Array.from({ length: 9 }, (_, k) => [mid - 8 + k, wall + 2 + k]).filter(([i, j]) => j < wall + 6));
    beam(Array.from({ length: 9 }, (_, k) => [mid + 8 - k, wall + 2 + k]).filter(([i, j]) => j < wall + 6));
    for (let j = wall + 2; j <= wall + 11; j++) { p(mid, j, C.wood); }
    for (let i = mid - 6; i <= mid + 6; i++) p(i, wall + 6, C.woodDark);
    // Door on the left, with a step.
    for (let j = 1; j <= 9; j++) for (let i = 7; i <= 12; i++) {
      if (j === 9 && (i === 7 || i === 12)) continue;
      const rim = i === 7 || i === 12 || j === 9;
      p(i, j, rim ? C.ink : ((i % 2) ? C.wood : C.woodDark));
    }
    p(11, 5, C.lamp);
    // Window on the right, lamp light behind smoked glass.
    for (let j = 5; j <= 11; j++) for (let i = 17; i <= 25; i++) {
      const rim = i === 17 || i === 25 || j === 5 || j === 11;
      const bar = i === 21 || j === 8;
      p(i, j, rim ? C.woodDeep : bar ? C.woodDark : lit ? (flicker() < 0 ? C.lamp : j > 8 || i > 21 || (flicker() > 0 && j > 6) ? C.lampLight : C.lamp) : C.a2);
    }
    // Roof: two thick slopes of dark shingles that overhang the walls.
    for (let k = 0; k <= 16; k++) {
      const j = wall - 1 + k;
      for (let w = 0; w < 4; w++) {
        const c = w === 0 ? C.ink : w === 3 ? C.ink : (k % 3 === 0 ? C.roofDark : C.roof);
        p(k, j + w - 1 + 1, c);
        p(32 - k, j + w - 1 + 1, w === 0 || w === 3 ? C.ink : (k % 3 === 0 ? C.roofDark : C.roofLight));
      }
    }
    // Ash lying on it.
    const rand = rng(31);
    for (let k = 0; k <= 16 && ash > 0; k++) {
      const j = wall + 3 + k, bump = rand() < 0.4 ? 1 : 0, d = Math.max(1, Math.round(ash * (0.75 + 0.25 * (k / 16))) + (ash > 1 ? bump : 0));
      for (let w = 0; w < d; w++) {
        const top = w === d - 1;
        p(k, j + w - 1, top ? C.a8 : C.a6);
        p(32 - k, j + w - 1, top ? C.a7 : C.a5);
      }
    }
    return { w: 33, h: wall + 20 + ash };
  }

  /** A lamp post `h` tall with a lantern on its arm, reaching to the right (or left with `flip`). */
  function lampPost(ctx, x, ground, h, flip = false, ash = 1) {
    const dir = flip ? -1 : 1;
    for (let j = 1; j <= h; j++) { px(ctx, x - 1, ground - j, C.ink); px(ctx, x + 2, ground - j, C.ink); px(ctx, x, ground - j, C.woodLight); px(ctx, x + 1, ground - j, C.woodDark); }
    const a = flip ? x + 2 : x - 1;
    for (let i = 0; i <= 11; i++) {
      const X = a + dir * i;
      px(ctx, X, ground - h - 3, C.ink); px(ctx, X, ground - h, C.ink);
      px(ctx, X, ground - h - 2, C.woodLight); px(ctx, X, ground - h - 1, C.woodDark);
      if (ash && i > 0 && i < 11) px(ctx, X, ground - h - 3, C.a7);
      if (ash > 1 && i > 1 && i < 9) px(ctx, X, ground - h - 4, C.a8);
    }
    px(ctx, a, ground - h - 1, C.ink); px(ctx, a, ground - h - 2, C.ink);
    px(ctx, a + dir * 11, ground - h - 1, C.ink); px(ctx, a + dir * 11, ground - h - 2, C.ink);
    const lx = x + (flip ? -10 : 3), ly = ground - h + 1;
    draw(ctx, S.lantern(), lx, ly - 1);
    return [lx + 4.5, ly + 6];
  }

  /** A row of wheat between x0 and x1; `dead(x)` says where the ash got to it. */
  function field(ctx, x0, x1, ground, seed, dead = () => false, h = 9) {
    const rand = rng(seed);
    for (let x = x0; x < x1; x += 3) {
      const gone = dead(x), tall = gone ? Math.round(h * 0.6 + rand() * 2) : Math.round(h - 1 + rand() * 2);
      const lean = gone ? (rand() < 0.5 ? -1 : 1) : 0;
      for (let j = 1; j <= tall; j++) {
        const gust = !gone && x + 3 < x1 && j > tall * 0.45 && Math.abs(x - x0 + 8 - loop() * (x1 - x0 + 24)) < 6 ? 1 : 0; // a breeze from the left
        const bend = gone && j > tall * 0.55 ? lean * Math.round((j - tall * 0.55) * 0.8) : gust, X = x + 1 + bend, y = ground - j;
        if (j < tall * 0.5) px(ctx, X, y, gone ? C.witheredDark : C.stem);
        else {
          px(ctx, X, y, gone ? C.withered : C.wheat);
          if (!gone) { px(ctx, X - 1, y, j % 2 ? C.wheatLight : C.wheatDark); px(ctx, X + 1, y, j % 2 ? C.wheatDark : C.wheat); }
          else if (j % 2) px(ctx, X - lean, y, C.witheredDark);
        }
      }
      if (gone) px(ctx, x + 1 + lean * Math.round(tall * 0.36), ground - tall, C.a6);
    }
  }

  /** A simple roof on posts that keeps ash off the crops below. */
  function shelter(ctx, x, w, ground, h, ash = 2) {
    for (const i of [x + 1, x + w - 3]) for (let j = 1; j <= h; j++) { px(ctx, i - 1, ground - j, C.ink); px(ctx, i, ground - j, C.woodLight); px(ctx, i + 1, ground - j, C.woodDark); px(ctx, i + 2, ground - j, C.ink); }
    const rand = rng(x + w);
    for (let i = x - 2; i < x + w + 2; i++) {
      const end = i === x - 2 || i === x + w + 1;
      px(ctx, i, ground - h - 4, C.ink); px(ctx, i, ground - h, C.ink);
      px(ctx, i, ground - h - 1, end ? C.ink : (i % 7 === 0 ? C.woodDeep : C.woodDark));
      px(ctx, i, ground - h - 2, end ? C.ink : (i % 7 === 0 ? C.woodDark : C.wood));
      px(ctx, i, ground - h - 3, end ? C.ink : C.woodLight);
      if (end) continue;
      const d = ash + (rand() < 0.35 ? 1 : 0) - (i < x || i > x + w - 1 ? 1 : 0);
      for (let k = 0; k < d; k++) px(ctx, i, ground - h - 4 - k, k === d - 1 ? C.a8 : C.a6);
    }
  }


  /** The icon moves in icon.gif: this many frames, then it starts over. The first frame is icon.png. */
  const ICON_FRAMES = 24;

  /** A sine wave from -1 to 1 that fits `times` whole periods into the icon's loop. It is 0 on the first frame. */
  function wave(f, times = 1) {
    return Math.sin(2 * Math.PI * f * times / ICON_FRAMES);
  }

  /** Lets a flame breathe: every pixel of the glass takes over a brighter (up) or darker neighbour. Brightest last. */
  function breathe(rows, up, levels = 'gGhw') {
    if (!up) return rows;
    const level = (x, y) => levels.indexOf(rows[y] && rows[y][x]);
    return rows.map((row, y) => [...row].map((ch, x) => {
      if (level(x, y) < 1) return ch; // the frame, and the dark corners of the glass
      const near = [[0, 0], [1, 0], [-1, 0], [0, 1], [0, -1]].map(([i, j]) => level(x + i, y + j)).filter((l) => l > 0);
      return levels[up > 0 ? Math.max(...near) : Math.min(...near)];
    }).join(''));
  }

  /** The 32×32 mod icon: a lantern in the ash, glowing through the storm. */
  function icon(f = 0) {
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d', { willReadFrequently: true });
    rect(c, 0, 0, W, H, C.r1);
    const inside = frame(c, W, H, 3, C.ink, null);
    const inner = (x, y) => inside(x, y) && x > 0 && y > 0 && x < W - 1 && y < H - 1;

    // The storm: rust sky, darker overhead, lit up around the lantern.
    vGradient(c, 0, 0, W, H, [C.r1, C.r2, C.r3, C.r4]);
    const flame = Math.round(0.9 * wave(f) + 0.9 * wave(f, 3)); // -1..1: how high the flame burns
    glow(c, 16, 16.5, 17.5 + flame * 0.9, [C.r4, '#7a4630', '#a05c31', '#c97f38', '#e8a24a'], inner);
    flakes(c, 1, 1, 30, 22, 14, 26, (x, y) => inner(x, y) && (x < 8 || x > 23 || y < 4), [C.a8, C.a7, C.a6],
      { fall: 0, blow: [Math.round(1.6 * wave(f)), Math.round(22 * f / ICON_FRAMES)] });

    // Ash drifted up around it.
    const drift = [24, 24, 24, 24, 25, 25, 25, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 26, 25, 25, 25, 24, 24, 23, 23, 23, 23];
    const lamp = shaded(breathe([
      '.....####.....',
      '....#....#....',
      '....#....#....',
      '..##########..',
      '.############.',
      '##############',
      '#gGGGGGGGGGGg#',
      '#GGhhhhhhhhGG#',
      '#GhhwwwwwwhhG#',
      '#GhwwwwwwwwhG#',
      '#GhwwwwwwwwhG#',
      '#GhwwwwwwwwhG#',
      '#GhhwwwwwwhhG#',
      '#GGhhhhhhhhGG#',
      '#gGGGGGGGGGGg#',
      '##############',
      '.############.',
    ], flame), {
      '#': { fill: C.iron, light: C.ironLight, dark: C.ironDark },
      g: { fill: C.lampDark }, G: { fill: C.lamp }, h: { fill: C.lampLight }, w: { fill: C.lampCore },
    }, { flat: 'gGhw' });
    draw(c, lamp, 8, 5);
    // A bar down the middle of the glass, and fresh ash on the cap.
    for (let y = 12; y <= 20; y++) { px(c, 15, y, C.iron); px(c, 16, y, C.ironDark); }
    [[11, 8], [12, 8], [19, 8], [20, 8], [10, 9], [11, 9], [12, 9], [13, 9], [18, 9], [19, 9], [20, 9], [21, 9], [22, 10], [9, 10], [10, 10]]
      .forEach(([x, y]) => px(c, x, y, y === 8 || x < 11 ? C.a9 : C.a8));

    for (let x = 0; x < W; x++) {
      for (let y = drift[x]; y < H; y++) {
        if (!inner(x, y)) continue;
        const k = y - drift[x], near = Math.abs(x - 15.5);
        let col = k === 0 ? C.a8 : k < 3 ? dither(x, y, 0.4, C.a7, C.a6) : dither(x, y, (k - 2) / 5, C.a6, C.a4);
        if (near < 13) col = mix(col, C.lamp, Math.max(0, 0.5 + flame * 0.07 - near * 0.035 - k * 0.05));
        px(c, x, y, col);
      }
    }

    // Bevelled edge: lit along the top and left, in shadow along the bottom and right.
    frame(c, W, H, 3, C.ink, null);
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
      if (!inner(x, y)) continue;
      const tl = !inner(x - 1, y) || !inner(x, y - 1), br = !inner(x + 1, y) || !inner(x, y + 1);
      if (tl && !br) px(c, x, y, y > 23 ? C.a9 : C.r6);
      else if (br && !tl) px(c, x, y, y > 23 ? C.a4 : C.r1);
    }
    return sub;
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = {
    C, rng, canvas, px, rect, scaled, shade, mix, dither, vGradient, glow, sprite, bevel, mask, draw, compose,
    outline, shaded, spriteCanvas, texture, textures, S, heights, grain, frame, haze, flakes, ridge, volcano, plume,
    sun, ashGround, cottage, lampPost, field, shelter, icon, clock, sway, loop, flicker, glint, turn, show, ready, param,
  };
})(window);
