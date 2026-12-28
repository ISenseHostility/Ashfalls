# Ashfalls

Volcanic ash storms for Minecraft. They darken the sky, bury the land, smother crops and leave richer soil behind.

## Which jar to use

| Minecraft | Fabric | Forge | NeoForge |
|---|---|---|---|
| 1.20.1 | `ashfalls-fabric-1.2.0+mc1.20.1.jar` | `ashfalls-forge-1.2.0+mc1.20.1.jar` | same file as Forge |
| 1.21.1 | `ashfalls-fabric-1.2.0+mc1.21.1.jar` | `ashfalls-forge-1.2.0+mc1.21.1.jar` | `ashfalls-neoforge-1.2.0+mc1.21.1.jar` |
| 26.1.2 | `ashfalls-fabric-1.2.0+mc26.1.2.jar` | `ashfalls-forge-1.2.0+mc26.1.2.jar` | `ashfalls-neoforge-1.2.0+mc26.1.2.jar` |
| 26.2 | `ashfalls-fabric-1.2.0+mc26.2.jar` | `ashfalls-forge-1.2.0+mc26.2.jar` | `ashfalls-neoforge-1.2.0+mc26.2.jar` |
| 26.3 | `ashfalls-fabric-1.2.0+mc26.3.jar` | `ashfalls-forge-1.2.0+mc26.3.jar` | `ashfalls-neoforge-1.2.0+mc26.3.jar` |
| 26.4.1 | `ashfalls-fabric-1.2.0+mc26.4.1.jar` | `ashfalls-forge-1.2.0+mc26.4.1.jar` | `ashfalls-neoforge-1.2.0+mc26.4.1.jar` |

Put the jar in the `mods` folder of both the server and every client, and keep them on the same version of the mod. Worlds from 1.0 and 1.1 carry on as they are. Fabric also needs [Fabric API](https://modrinth.com/mod/fabric-api).

## Storms

A storm arrives every 5 to 10 in-game days.

| Tier | Chance | Length | Deepest ash | View |
|---|---|---|---|---|
| Light Ashfall | 60% | 5 min | 2 layers | 96 blocks |
| Ashfall | 30% | 10 min | 4 layers | 48 blocks |
| Ashstorm | 10% | 15 min | 8 layers, a full block | 16 blocks |

The sky turns rust-grey and the ground rumbles for a minute before the ash starts. Haze and a dim red sun stay for half a day afterwards. It never rains during a storm.

- **Ash** settles in layers under open sky. Walking through 3 or more layers slows you by 15%. Rain washes it away layer by layer, and a shovel clears it at once and gives Ash Piles.
- **Crops** under open sky stop growing in any storm. Ashstorms also set them back and turn them into Withered Crops, which only drop seeds. Any roof protects them, including glass and leaves.
- **Ashen Farmland** is what ash turns farmland into. Crops grow 25% faster on it for the next 3 harvests.
- **Ash Lung** sets in after 60 seconds in the open during an Ashfall or Ashstorm. It slows natural healing and makes sprinting cost more hunger. It clears after 30 seconds under cover.
- **Grass and leaves** turn grey while ash falls, more so in stronger storms, and get their colour back over 2 days. Leaves without a biome colour, such as cherry, stay as they are.
- **Lanterns and torches** glow in the fog, more so the thicker it gets, so a lit path is easier to follow. Soul, copper and redstone lights glow in their own colour. Lights indoors or behind a wall do not.
- **Ashstorms** put out campfires and candles under open sky, and undead do not burn in daylight while one lasts.

## Blocks and items

- **Ash Vane** points into the wind of a coming storm and gives a redstone signal during the minute of warning: 5 for a Light Ashfall, 10 for an Ashfall and 15 for an Ashstorm. A comparator reads the same strength from the warning until the ash stops falling.
- **Ashen Cloak** goes in the chest slot. Mobs notice you from 30% less far during a storm while you are outdoors.
- **Potash** works like bone meal, also in dispensers. On Ashen Farmland it feeds a crop twice.
- **Smoked Glass** and its panes are tinted. The block takes 4 levels off the light that passes through it. Both need Silk Touch to pick up again.
- **Ashen Plaster** comes plain, framed or braced, with oak, spruce or dark oak beams.
- **Cloth Mask** keeps Ash Lung away and wears out while ash falls on you.

Ripening a crop with bone meal or Potash uses up one of the 3 harvests of Ashen Farmland, like growing it does.

## Recipes

| Item | Ingredients |
|---|---|
| Ash Block | 4 Ash Piles in a square, and back again |
| 2 Ash Bricks | 2 Ash Piles and 2 Clay Balls in a checkerboard |
| 6 Ash Layers | 3 Ash Blocks in a row |
| Ash Brick Stairs, Slab, Wall, Chiseled Ash Bricks | Like other bricks, also in the stonecutter |
| 8 Ashen Plaster | 4 Ash Piles in the corners, 4 Sand at the sides, a Water Bucket in the middle |
| 8 Framed Ashen Plaster | 8 Ashen Plaster around an oak, spruce or dark oak log |
| 4 Braced Ashen Plaster | 4 Framed Ashen Plaster of one wood in a square |
| 8 Smoked Glass | 8 Glass around an Ash Pile |
| Smoked Glass Panes | 16 from 6 Smoked Glass, or 8 from 8 Glass Panes around an Ash Pile |
| Potash | Smelt an Ash Pile |
| Ash Vane | 3 Copper Ingots above and beside an Iron Ingot, with another Iron Ingot below |
| Ashen Cloak | String between 2 Wool, above 2 rows of Ash Pile, Wool, Ash Pile. Repair it with wool |
| Cloth Mask | Wool between 2 String. Repair it with wool |

The recipe book shows every shape.

## Commands

These need operator rights, or cheats in single player.

| Command | What it does |
|---|---|
| `/ashfall start light`, `ashfall` or `ashstorm` | Starts a storm right away |
| `/ashfall warn light`, `ashfall` or `ashstorm` | Announces a storm, which starts a minute later |
| `/ashfall stop` | Ends the storm and the haze |
| `/ashfall status` | Shows the storm, or the time until the next one |
| `/ashfall reload` | Applies changes to the config file |

## Config

`config/ashfalls.toml` is created on the first start and explains every setting. It covers how often storms come, their length and depth, allowed dimensions and biomes, each difficulty effect, and particles, fog, the glow of lights, grey plants and sound for each player.

If the file has a mistake in it, the log names the line, that setting uses its default, and the file is left as it is.

## For datapacks and other mods

| Block tag | Meaning |
|---|---|
| `ashfalls:ash_resistant_crops` | Crops that keep growing and never wither. Torchflowers and pitcher plants by default |
| `ashfalls:ash_cannot_settle_on` | Blocks that never collect ash. Ice, magma blocks and barriers by default |
| `ashfalls:glows_in_fog` | Blocks that glow in ash fog while they give light. Redstone torches, campfires, candles and jack o'lanterns by default. Most lanterns and torches glow without it, also those from other mods |

Crops from other mods are affected if they are in the `minecraft:crops` tag. They are set back in an Ashstorm but never wither, because the mod only knows the seeds of vanilla crops.

## Building

You need JDK 25 to run Gradle. It downloads JDK 17 and 21 for the older versions by itself.

```bash
./gradlew collectJars
```

The finished jars land in `build/jars`. To build just one, use for example `./gradlew :neoforge-1.21.1:build`.

Every folder in `targets` is one jar. Its `gradle.properties` lists the source folders from `src` that go into it, from shared code to single-version code. Recipes, models, loot tables and tags come from `tools/generate_data.py`, and textures from `tools/generate_textures.py`. Run those after changing them, not the files they write.

## License

[MIT](LICENSE). You may use, change and share the mod, also in modpacks, as long as the license text stays with it.
