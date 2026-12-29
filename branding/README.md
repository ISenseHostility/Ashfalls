# Branding

Everything here is rendered from code: small HTML pages draw pixel art on a canvas and scale it up without smoothing. The images are ready to use, so you only need this if you want to change them.

| File | Size | Used for |
| --- | --- | --- |
| [`icon.png`](icon.png) | 512×512 | Project icon on CurseForge. A 256×256 copy is the mod's icon in the game |
| [`icon.gif`](icon.gif) | 512×512 | The same icon, animated. Its first frame is `icon.png` |
| [`logo.png`](logo.png) | 872×300 | Icon and name side by side, on a transparent background |
| [`banner.png`](banner.png) | 1600×512 | Top of the README and the CurseForge page |
| [`storms.png`](storms.png) | 1600×640 | The three kinds of storm |
| [`storm-day.png`](storm-day.png) | 1600×400 | How a storm goes, step by step |
| [`footer.png`](footer.png) | 1600×208 | Bottom of the README and the CurseForge page |
| [`headers/`](headers) | 1600×160 | Section headers |
| [`badges/`](badges) | 80 high, shown at 40 | Loaders, Minecraft LTS versions, license, dependency and links |
| [`items/`](items) | 64×64, shown at 32 | Item and block icons, straight from the in-game textures |
| [`screenshots/`](screenshots) | 1280×720 | Photos from the game. These aren't rendered by the script |

The README links to these images by path, and [`curseforge.html`](../curseforge.html) loads them from the `latest` branch on GitHub. Keep the file names when you change an image, and both pages pick up the new one.

## Rendering

You need Node.js.

```bash
cd branding
npm install
npx playwright install chromium
node render.js
```

`node render.js header` renders only the files with "header" in their path. `node render.js sprites` makes a preview sheet of every sprite in `build/sprites.png`. Rendering `icon.png` also updates the mod's own icon in `src/`.

To add a section header or a badge, add a line to the lists at the top of [`render.js`](render.js).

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
