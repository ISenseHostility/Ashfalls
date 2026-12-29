# Branding

Everything here is rendered from code: small HTML pages draw pixel art on a canvas and scale it up without smoothing. The images are ready to use, so you only need this if you want to change them.

| File | Size | Used for |
| --- | --- | --- |
| [`icon.gif`](icon.gif) | 512×512 | Project icon on CurseForge. A 256×256 copy of `icon.png` is the mod's icon in the game |
| [`logo.gif`](logo.gif) | 872×300 | Icon and name side by side, on a transparent background |
| [`banner.gif`](banner.gif) | 1600×512 | Top of the README and the CurseForge page |
| [`storms.gif`](storms.gif) | 1600×640 | The three kinds of storm |
| [`storm-day.gif`](storm-day.gif) | 1600×400 | How a storm goes, step by step |
| [`footer.gif`](footer.gif) | 1600×208 | Bottom of the README and the CurseForge page |
| [`headers/`](headers) | 1600×160 | Section headers |
| [`badges/`](badges) | 80 high, shown at 40 | Loaders, Minecraft LTS versions, license, dependency and links |
| [`items/`](items) | 64×64, shown at 32 | Item and block icons, straight from the in-game textures |
| [`screenshots/`](screenshots) | 1280×720 | Photos from the game. These aren't rendered by the script |

Every GIF has a PNG of the same name next to it: its first frame, for places that don't show GIFs. Don't delete those, because older versions of the CurseForge page load them.

The README links to these images by path, and [`curseforge.html`](../curseforge.html) loads them from the `latest` branch on GitHub. Keep the file names when you change an image, and both pages pick up the new one.

## Rendering

You need Node.js.

```bash
cd branding
npm install
npx playwright install chromium
node render.js
```

`node render.js header` renders only the files with "header" in their path. `node render.js .gif` renders only what moves, and `node render.js sprites` makes a preview sheet of every sprite in `build/sprites.png`. Rendering `icon.png` also updates the mod's own icon in `src/`.

To add a section header or a badge, add a line to the lists at the top of [`render.js`](render.js).

## Movement

A page that moves hands its drawing to `show` in [`pixel.js`](src/lib/pixel.js), which draws one frame at a time. `clock` holds the current frame, and everything that moves reads it, mostly through `sway`, `loop` and `flicker`. A frame takes 80 ms.

- The first frame has to be the picture without any movement, because it's also the PNG.
- Use a multiple of 24 frames, so that everything is back in its place at the end of the loop.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

## Palette

| | Colours |
| --- | --- |
| Storm sky | `#1a1214` `#241819` `#33221f` `#472d27` `#5b3a30` `#744a3a` `#915f48` |
| Ash | `#332d2f` `#5f5759` `#7a7172` `#b7ada9` `#d3cac4` `#ece5de` `#ffffff` |
| Embers | `#64241a` `#a93a1e` `#f0632e` `#ff9a66` |
| Lantern light | `#c97f2c` `#ffc25c` `#ffe3a0` `#fff7dc` |
| Outlines | `#181013` |

## Credits

- Fonts: [Jersey 10](https://fonts.google.com/specimen/Jersey+10), [Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans) and [Silkscreen](https://fonts.google.com/specimen/Silkscreen), under the [SIL Open Font License](src/fonts/OFL.txt).
- The CurseForge and GitHub glyphs come from [Simple Icons](https://simpleicons.org/) (CC0). The names and logos belong to their owners.
- The drawing engine is shared with [Primitive Start](https://github.com/ISenseHostility/PrimitiveStart), under the MIT License.
