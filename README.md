<div align="center">

<img src="branding/banner.gif" alt="Ashfalls: when the sky turns grey, the land goes under" width="100%">

[![Minecraft LTS: 1.20.1, 1.21.1, 26.x](https://img.shields.io/badge/Minecraft%20LTS-1.20.1%20%7C%201.21.1%20%7C%2026.x-f0632e?style=for-the-badge&labelColor=33221f)](#supported-versions)
[![Loaders: Fabric, Forge, NeoForge](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-f0632e?style=for-the-badge&labelColor=33221f)](#installation)
[![License: MIT](https://img.shields.io/badge/License-MIT-f0632e?style=for-the-badge&labelColor=33221f)](LICENSE)
[![Downloads on CurseForge](https://img.shields.io/curseforge/dt/1279971?style=for-the-badge&logo=curseforge&logoColor=white&label=CurseForge&labelColor=33221f&color=f16436)](https://www.curseforge.com/minecraft/mc-mods/ashfalls)

<a href="https://www.curseforge.com/minecraft/mc-mods/ashfalls"><img src="branding/badges/curseforge.png" alt="Download on CurseForge" height="40"></a>
<a href="#supported-versions"><img src="branding/badges/minecraft-lts.png" alt="Minecraft LTS: 1.20.1, 1.21.1 and 26.x" height="40"></a>
<a href="LICENSE"><img src="branding/badges/license-mit.png" alt="MIT License" height="40"></a>
<br>
<a href="https://fabricmc.net/use/"><img src="branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="branding/badges/requires-fabric-api.png" alt="On Fabric, needs Fabric API" height="40"></a>

[Features](#features) · [Storms](#storms) · [Screenshots](#screenshots) · [Blocks and items](#blocks-and-items) · [Installation](#installation) · [Supported versions](#supported-versions) · [Configuration](#configuration) · [FAQ](#faq) · [Support](#support)

</div>

<a name="about"></a>
<img src="branding/headers/about.gif" alt="About" width="100%">

**Ashfalls** brings volcanic ash storms to Minecraft. Every few days the sky turns rust-grey, the ground rumbles, and ash starts to fall. It buries roads and roofs, smothers crops, and swallows the view until only your lanterns show the way home.

Then the wind drops, a dim red sun hangs in the haze, and you dig yourself out. What the ash leaves behind is worth it: **richer soil**, and a new set of moody building blocks.

<a name="features"></a>
<img src="branding/headers/features.gif" alt="Features" width="100%">

- **🌋 Three kinds of storm:** a Light Ashfall, an Ashfall or a full Ashstorm arrives every 5 to 10 in-game days, always with a minute of warning.
- **🌫️ Ash that piles up:** it settles in layers under open sky, up to a full block deep. Three layers or more slow you down.
- **🌧️ Ways to clear it:** a shovel removes ash at once and gives you Ash Piles. Rain washes it away layer by layer.
- **🌾 Crops need a roof:** under open sky they stop growing while ash falls, and an Ashstorm withers them. Any roof will do, even glass or leaves.
- **🌱 Richer soil afterwards:** ash turns farmland into Ashen Farmland, where crops grow 25% faster for the next 3 harvests.
- **🧑‍🌾 Villages recover:** farmer villagers clear Withered Crops once the ash has stopped falling, and plant their fields again.
- **😷 Ash Lung:** after a minute in the open during an Ashfall or Ashstorm, you heal more slowly and sprinting makes you hungrier. Wear a Cloth Mask or get under cover.
- **🏮 Lanterns in the fog:** lanterns, torches, campfires, candles and jack o'lanterns glow in ash fog, more so the thicker it gets, so a lit path is easier to follow.
- **🍂 A grey land:** grass and leaves lose their colour while ash falls and get it back over the next 2 days.
- **🧟 Dangerous daylight:** undead don't burn during an Ashstorm, and campfires and candles under open sky go out.
- **🧭 Ash Vane:** it points into the wind of a coming storm and gives off a redstone signal, so you can close shutters or ring a bell in time.
- **🧥 Ashen Cloak:** mobs notice you from 30% less far while you walk through a storm.
- **🧱 Blocks for moody villages:** Ash Bricks, Smoked Glass, and Ashen Plaster with oak, spruce or dark oak beams.
- **⚙️ Your rules:** 36 settings for how often storms come, how deep the ash gets, what it does to you and how it looks.
- **💬 In your language:** English, German, Dutch, French, Spanish, Brazilian Portuguese and Simplified Chinese.
- **🌐 Multi-loader:** the same features on Fabric, Forge and NeoForge, for Minecraft 1.20.1, 1.21.1 and 26.x (all **LTS**).

<a name="storms"></a>
<img src="branding/headers/storms.gif" alt="Three kinds of storm" width="100%">

<img src="branding/storms.gif" alt="Light Ashfall: 60% of storms, 5 minutes, 2 layers deep, you see 96 blocks far. Ashfall: 30% of storms, 10 minutes, 4 layers deep, 48 blocks. Ashstorm: 10% of storms, 15 minutes, a full block deep, 16 blocks." width="100%">

| Storm | Chance | Length | Deepest ash | View | Crops outdoors | Ash Lung |
| --- | :---: | :---: | :---: | :---: | --- | :---: |
| **Light Ashfall** | 60% | 5 min | 2 layers | 96 blocks | Stop growing | No |
| **Ashfall** | 30% | 10 min | 4 layers | 48 blocks | Stop growing | Yes |
| **Ashstorm** | 10% | 15 min | 8 layers, a full block | 16 blocks | Stop growing and wither | Yes |

<a name="how-a-storm-goes"></a>
<img src="branding/headers/storm-day.gif" alt="How a storm goes" width="100%">

<img src="branding/storm-day.gif" alt="A minute of warning, then ash falls for 5 to 15 minutes, then a red sun and haze for half a day, then you dig out and find richer soil" width="100%">

1. **A warning.** The sky turns rust-grey, the ground rumbles, and every Ash Vane swings into the wind. You have one minute to get inside.
2. **Ash falls.** It settles in layers under open sky. Stay under cover, or wear a Cloth Mask.
3. **A red sun.** The ash stops, but haze and a dim red sun stay for half an in-game day.
4. **Dig out.** Shovel the ash off your roads and fields and keep the Ash Piles for crafting, or wait for rain.
5. **Rich soil.** Farmland that got ash on it is now Ashen Farmland. Plant again: the next 3 harvests grow 25% faster.

> [!TIP]
> Hang a lantern every 10 blocks or so along your paths. In an Ashstorm you only see 16 blocks far, but each lantern glows through the fog and leads you to the next.

<a name="screenshots"></a>
<img src="branding/headers/screenshots.gif" alt="Screenshots" width="100%">

<table>
<tr>
<td align="center" width="50%"><img src="branding/screenshots/ashfall.jpg" alt="Ash falling on a village in the hills"><br>An Ashfall over a village</td>
<td align="center" width="50%"><img src="branding/screenshots/after-the-storm.jpg" alt="The same village covered in ash after the storm"><br>The same village once it's over</td>
</tr>
<tr>
<td align="center" width="50%"><img src="branding/screenshots/house-before.jpg" alt="A house with a green garden and trees"><br>A quiet day</td>
<td align="center" width="50%"><img src="branding/screenshots/house-after.jpg" alt="The same house buried in ash, with grey trees"><br>The day after an Ashstorm</td>
</tr>
<tr>
<td align="center" width="50%"><img src="branding/screenshots/lanterns-dusk.jpg" alt="Lanterns glowing in the ash fog at dusk"><br>Lanterns in the fog at dusk</td>
<td align="center" width="50%"><img src="branding/screenshots/lanterns-night.jpg" alt="Lanterns glowing in the ash fog at night"><br>The same street at night</td>
</tr>
</table>

<a name="blocks-and-items"></a>
<img src="branding/headers/blocks-and-items.gif" alt="Blocks and items" width="100%">

| | Item | What it's for |
| :---: | --- | --- |
| <img src="branding/items/ash_pile.png" alt="" width="32" height="32"> | **Ash Pile** | What you get for shovelling ash. Everything below is made from it, except the vane and the mask. |
| <img src="branding/items/cloth_mask.png" alt="" width="32" height="32"> | **Cloth Mask** | Keeps Ash Lung away. It wears out while ash falls on you and is repaired with wool. |
| <img src="branding/items/ashen_cloak.png" alt="" width="32" height="32"> | **Ashen Cloak** | Goes in the chest slot. Mobs notice you from 30% less far while you're outdoors in a storm. Repaired with wool. |
| <img src="branding/items/ash_vane.png" alt="" width="32" height="32"> | **Ash Vane** | Points into the wind and gives a redstone signal during the minute of warning: 5 for a Light Ashfall, 10 for an Ashfall, 15 for an Ashstorm. A comparator reads the same strength until the ash stops falling. |
| <img src="branding/items/potash.png" alt="" width="32" height="32"> | **Potash** | Works like bone meal, also in dispensers. On Ashen Farmland it feeds a crop twice. |
| <img src="branding/items/smoked_glass.png" alt="" width="32" height="32"> | **Smoked Glass** | Tinted glass and panes. The block takes 4 levels off the light that passes through. Pick it up with Silk Touch. |
| <img src="branding/items/ash_bricks.png" alt="" width="32" height="32"><img src="branding/items/chiseled_ash_bricks.png" alt="" width="32" height="32"> | **Ash Bricks** | With stairs, slabs, walls and a chiseled block. |
| <img src="branding/items/ashen_plaster.png" alt="" width="32" height="32"><img src="branding/items/spruce_framed_ashen_plaster.png" alt="" width="32" height="32"><img src="branding/items/dark_oak_braced_ashen_plaster.png" alt="" width="32" height="32"> | **Ashen Plaster** | Plain, framed or braced, with oak, spruce or dark oak beams, for timber-framed houses. |
| <img src="branding/items/ash_block.png" alt="" width="32" height="32"> | **Ash Block** | Ash packed into a block. It makes Ash Layers for decoration, too. Rain and storms leave the ones you place alone. |

Ripening a crop with bone meal or Potash uses up one of the 3 harvests of Ashen Farmland, like growing it does.

<a name="recipes"></a>
<img src="branding/headers/recipes.gif" alt="Recipes" width="100%">

<details>
<summary><b>Show every recipe</b></summary>
<br>

| | Makes | From |
| :---: | --- | --- |
| <img src="branding/items/ash_block.png" alt="" width="32" height="32"> | Ash Block | 4 Ash Piles in a square, and back again |
| <img src="branding/items/ash_block.png" alt="" width="32" height="32"> | 6 Ash Layers | 3 Ash Blocks in a row |
| <img src="branding/items/ash_bricks.png" alt="" width="32" height="32"> | 2 Ash Bricks | 2 Ash Piles and 2 Clay Balls in a checkerboard |
| <img src="branding/items/chiseled_ash_bricks.png" alt="" width="32" height="32"> | Ash Brick Stairs, Slab and Wall, Chiseled Ash Bricks | Ash Bricks, in the same shapes as other bricks, also in the stonecutter |
| <img src="branding/items/ashen_plaster.png" alt="" width="32" height="32"> | 8 Ashen Plaster | 4 Ash Piles in the corners, 4 Sand at the sides, a Water Bucket in the middle |
| <img src="branding/items/oak_framed_ashen_plaster.png" alt="" width="32" height="32"> | 8 Framed Ashen Plaster | 8 Ashen Plaster around an oak, spruce or dark oak log |
| <img src="branding/items/oak_braced_ashen_plaster.png" alt="" width="32" height="32"> | 4 Braced Ashen Plaster | 4 Framed Ashen Plaster of one wood in a square |
| <img src="branding/items/smoked_glass.png" alt="" width="32" height="32"> | 8 Smoked Glass | 8 Glass around an Ash Pile |
| <img src="branding/items/smoked_glass.png" alt="" width="32" height="32"> | Smoked Glass Panes | 16 from 6 Smoked Glass, or 8 from 8 Glass Panes around an Ash Pile |
| <img src="branding/items/potash.png" alt="" width="32" height="32"> | Potash | Smelt an Ash Pile |
| <img src="branding/items/ash_vane.png" alt="" width="32" height="32"> | Ash Vane | 3 Copper Ingots above and beside an Iron Ingot, with another Iron Ingot below |
| <img src="branding/items/ashen_cloak.png" alt="" width="32" height="32"> | Ashen Cloak | String between 2 Wool, above 2 rows of Ash Pile, Wool, Ash Pile |
| <img src="branding/items/cloth_mask.png" alt="" width="32" height="32"> | Cloth Mask | Wool between 2 String |

</details>

The recipe book in the game shows every shape.

<a name="installation"></a>
<img src="branding/headers/installation.gif" alt="Installation" width="100%">

1. Install [Fabric](https://fabricmc.net/use/), [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) for your Minecraft version.
2. Download Ashfalls from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ashfalls/files) and put the jar for that loader and version in your `mods` folder. The file name says which one it is: `ashfalls-<loader>-<mod version>+mc<minecraft version>.jar`.
3. On Fabric, add [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) as well. Forge and NeoForge need nothing else.

For multiplayer, install it on the server and on every client, and keep them all on the same version of the mod.

<a name="supported-versions"></a>
<img src="branding/headers/supported-versions.gif" alt="Supported versions" width="100%">

Minecraft 1.20.1, 1.21.1 and 26.x are long-term support (**LTS**) versions. They all have the same features, and all get new ones and bug fixes together.

| Minecraft | Fabric | Forge | NeoForge | Support |
| --- | :---: | :---: | :---: | --- |
| **26.x:** 26.4.1 | ✅ | ✅ | ✅ | **LTS**, latest |
| **26.x:** 26.3 | ✅ | ✅ | ✅ | **LTS** |
| **26.x:** 26.2 | ✅ | ✅ | ✅ | **LTS** |
| **26.x:** 26.1.2 | ✅ | ✅ | ✅ | **LTS** |
| **1.21.1** | ✅ | ✅ | ✅ | **LTS** |
| **1.20.1** | ✅ | ✅ | ✅ Use the Forge jar | **LTS** |

<a name="configuration"></a>
<img src="branding/headers/configuration.gif" alt="Configuration" width="100%">

The config file is created the first time you start the game, at `config/ashfalls.toml`, with an explanation above every setting. Change it and run `/ashfall reload`; you don't have to restart. If there's a mistake in the file, the log names the line, that setting uses its default, and the file stays as it is.

<details>
<summary><b>Show every setting</b></summary>
<br>

**When and where storms happen** (`[storms]`)

| Setting | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Whether storms start on their own. Commands still work when this is off. |
| `min_days_between`, `max_days_between` | `5`, `10` | Shortest and longest gap between storms, in in-game days. |
| `warning_seconds` | `60` | How long the sky darkens before ash starts to fall. |
| `aftermath_minutes` | `10` | How long the haze and red sun stay afterwards. 10 minutes is half an in-game day. |
| `light_ashfall_chance`, `ashfall_chance`, `ashstorm_chance` | `60`, `30`, `10` | How likely each kind of storm is, compared to the others. |
| `light_ashfall_minutes`, `ashfall_minutes`, `ashstorm_minutes` | `5`, `10`, `15` | How long each kind lasts, in real minutes. |
| `dimensions` | `["minecraft:overworld"]` | Dimensions that can have storms. |
| `biomes` | `[]` | Biomes that ash falls in, as ids or `#tags`, like `["plains", "#is_forest"]`. Empty means every biome. |
| `excluded_biomes` | `[]` | Biomes that never get ash. This wins over `biomes`. |

**How ash settles** (`[ash]`)

| Setting | Default | What it does |
| --- | --- | --- |
| `light_ashfall_max_layers`, `ashfall_max_layers`, `ashstorm_max_layers` | `2`, `4`, `8` | Deepest ash each kind of storm can leave. 8 layers are a full block. |
| `build_up_speed` | `1` | How fast ash piles up. `2` is twice as fast, and `0` stops it from settling. |
| `rain_clears_ash` | `true` | Whether rain and snow wash fallen ash away, one layer at a time. |
| `foliage_recovery_days` | `2` | In-game days until grass and leaves have their colour back. `0` keeps them from turning grey. |

**What storms do to crops, players and mobs** (`[difficulty]`)

| Setting | Default | What it does |
| --- | --- | --- |
| `storms_stop_crop_growth` | `true` | Crops under open sky stop growing while ash falls. |
| `ashstorms_damage_crops` | `true` | Ashstorms set crops under open sky back and wither them. |
| `crop_damage_chance` | `0.35` | Chance that ash landing on a crop in an Ashstorm damages it. |
| `ashen_farmland_growth_bonus` | `0.25` | Extra growth on Ashen Farmland. `0.25` is 25% faster. |
| `farmers_clear_withered_crops` | `true` | Whether farmer villagers clear withered wheat, carrots, potatoes and beetroots once the ash stops, and plant again. |
| `ash_lung` | `true` | Whether breathing ash without a Cloth Mask causes Ash Lung. |
| `ash_lung_seconds` | `60` | Seconds in the open before Ash Lung sets in. It clears twice as fast under cover. |
| `deep_ash_slows_players` | `true` | Whether 3 or more layers of ash slow players by 15%. |
| `ashstorms_shield_undead` | `true` | Whether undead are safe from daylight during an Ashstorm. |
| `ashstorms_put_out_fires` | `true` | Whether Ashstorms put out campfires and candles under open sky. |
| `ashen_cloak_stealth` | `0.3` | How much an Ashen Cloak shortens the distance at which mobs notice you. |

**Looks and sound, for each player** (`[client]`)

| Setting | Default | What it does |
| --- | --- | --- |
| `particle_density` | `1` | Amount of falling ash. `0` turns the particles off. |
| `fog_strength` | `1` | How much storms reduce your view. `0` turns the fog off. |
| `lantern_glow` | `1` | Strength of the glow around lanterns and torches in the fog. |
| `grey_foliage` | `true` | Whether grass and leaves look grey after a storm. |
| `sound_volume` | `1` | Volume of the wind and the rumble. |

</details>

<a name="commands"></a>
<img src="branding/headers/commands.gif" alt="Commands" width="100%">

These need operator rights, or cheats in single player.

| Command | What it does |
| --- | --- |
| `/ashfall start light`, `ashfall` or `ashstorm` | Starts a storm right away. |
| `/ashfall warn light`, `ashfall` or `ashstorm` | Announces a storm, which starts a minute later. |
| `/ashfall stop` | Ends the storm and the haze. |
| `/ashfall status` | Shows the storm, or the time until the next one, or that storms are turned off. |
| `/ashfall reload` | Applies changes to the config file. |

<a name="compatibility"></a>
<img src="branding/headers/compatibility.gif" alt="Compatibility" width="100%">

- **Crops from other mods** are affected if they're in the block tag `#minecraft:crops`. An Ashstorm sets them back a stage but never withers them, because the mod only knows the seeds of vanilla crops.
- **Lights from other mods** glow in ash fog too, if they're lanterns or torches. Add anything else that gives light to `#ashfalls:glows_in_fog`.
- **Sodium** works, on all versions that both mods are made for: ash fog, grey plants and the glow of lanterns look the same as without it.
- **Masks from other mods** can keep Ash Lung away too, if you add them to the item tag `#ashfalls:ash_masks`. They wear out in the ash like a Cloth Mask.
- **Changing a tag:** use a datapack.

| Block tag | What's in it |
| --- | --- |
| `#ashfalls:ash_resistant_crops` | Crops that keep growing and never wither. Torchflowers and pitcher plants by default. |
| `#ashfalls:ash_cannot_settle_on` | Blocks that never collect ash. Ice, magma blocks and barriers by default. |
| `#ashfalls:glows_in_fog` | Blocks that glow in ash fog while they give light. Redstone torches, campfires, candles and jack o'lanterns by default. |

| Item tag | What's in it |
| --- | --- |
| `#ashfalls:ash_masks` | Headgear that keeps Ash Lung away. The Cloth Mask by default. |

Found a mod that doesn't get along? Please [open an issue](https://github.com/ISenseHostility/Ashfalls/issues).

<a name="faq"></a>
<img src="branding/headers/faq.gif" alt="FAQ" width="100%">

**Can I add it to an existing world?**<br>
Yes. The first storm arrives after 5 to 10 in-game days, or right away with `/ashfall start light`.

**Does it need to be on the server?**<br>
Yes. In multiplayer, install it on the server and on every client.

**How do I keep my farm alive?**<br>
Put a roof over it. Glass and leaves work too, so the crops still get light.

**What happens to village farms?**<br>
Crops under open sky wither in an Ashstorm, like yours do. Farmers clear the withered wheat, carrots, potatoes and beetroots afterwards and plant them again. That needs the game rule for mob griefing to be on, like all their work in the field. Withered melon and pumpkin stems are up to you.

**How do I get rid of all that ash?**<br>
A shovel clears it at once, and rain washes it away over time. You can also lower `ashstorm_max_layers` or `build_up_speed` in the config.

**The storms are too much for me. Can I tone them down?**<br>
Every effect has its own setting. You can also turn `enabled` off and only start storms by command, for example for an event on your server.

**Does it work with Sodium?**<br>
Yes. On NeoForge 26.x you need Ashfalls 1.3.0 or newer, because before that the fog left out the land.

**Does it work with shader packs?**<br>
That hasn't been tested yet. If storms look wrong with yours, please [open an issue](https://github.com/ISenseHostility/Ashfalls/issues) and say which one it is.

**I play NeoForge on 1.20.1. Which file do I need?**<br>
The Forge jar. It runs on both.

<a name="building-from-source"></a>
<img src="branding/headers/building.gif" alt="Building from source" width="100%">

Gradle has to run on JDK 25. It downloads JDK 17 and 21 for the older Minecraft versions by itself.

```bash
git clone https://github.com/ISenseHostility/Ashfalls.git
cd Ashfalls
./gradlew collectJars
```

The finished jars land in `build/jars`. To build just one, use for example `./gradlew :neoforge-1.21.1:build`.

| Path | What's in it |
| --- | --- |
| [`src/`](src) | The mod: shared code, and folders for the parts that differ per loader or Minecraft version |
| [`targets/`](targets) | One folder per jar. Its `gradle.properties` lists the source folders that go into it |
| [`tools/`](tools) | Scripts that write the recipes, models, loot tables and tags (`generate_data.py`) and the textures (`generate_textures.py`). Change those, not the files they write. `publish_curseforge.py` uploads the jars |
| [`test/`](test) | A test that plays the finished jars on real servers. Run it with `python3 test/servertest.py --accept-eula` |
| [`branding/`](branding) | Logo, banner, diagrams, headers and badges, rendered from code |

<details>
<summary><b>Publishing to CurseForge</b></summary>
<br>

The [`publish-curseforge`](.github/workflows/publish-curseforge.yml) workflow builds every jar and uploads them. It only runs when you start it by hand.

Set it up once:

1. Create an API token on CurseForge, under [API tokens](https://authors.curseforge.com/#/settings/api-tokens), and add it on GitHub as the repository secret `CURSEFORGE_TOKEN` (Settings > Secrets and variables > Actions).
2. Put the mod's project ID in `curseforge_project_id` in `gradle.properties`. It's in the project's address on [authors.curseforge.com](https://authors.curseforge.com/).

Then, for every release:

1. Raise `mod_version` in `gradle.properties` and describe the changes in [CHANGELOG.md](CHANGELOG.md), under a heading with the same version. That text becomes the changelog on CurseForge.
2. On GitHub, open Actions > publish-curseforge > Run workflow. Tick **Dry run** first if you only want to see what it would upload.

If some files fail, start a new run and pick only the Minecraft version and loader that failed. "Re-run jobs" would upload the others twice.

</details>

<a name="support"></a>
<img src="branding/headers/support.gif" alt="Support" width="100%">

Bugs, crashes and ideas go to the [issue tracker](https://github.com/ISenseHostility/Ashfalls/issues). Please include your Minecraft version, mod loader and a log if something crashed. What changed in each version is in the [changelog](CHANGELOG.md).

Ashfalls is released under the [MIT License](LICENSE). You may use, change and share it, also in modpacks, as long as the license text stays with it.

<img src="branding/footer.gif" alt="Mind the ash" width="100%">
