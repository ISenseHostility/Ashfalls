# Changelog

## 1.4.0

Worlds and settings from earlier versions carry on as they are.

### Added

- Farmer villagers clear up after an Ashstorm: once the ash has stopped falling, they take out withered wheat, carrots, potatoes and beetroots and plant again. They leave withered melon and pumpkin stems to you
- Setting `farmers_clear_withered_crops` turns that off

### Fixed

- Farmer villagers keep working when ash has turned their whole field into Ashen Farmland. Before, they no longer saw it as a field, and stopped harvesting and planting

## 1.3.1

Update the server and every client together. Worlds and settings from earlier versions carry on as they are.

### Fixed

- Ash Layers that you place yourself stay the way you left them: rain no longer washes them away, and storms no longer bury them. Layers from before this update still count as fallen ash, so pick up and place again the ones you want to keep
- Biomes and dimensions in the config also work without `minecraft:` in front. Before, `biomes = ["plains"]` meant that ash fell nowhere
- Lists in the config can go over several lines, and biome tags can stand in single quotes
- `/ashfall status` no longer promises a next storm while storms or the weather cycle are turned off

## 1.3.0

Worlds and settings from earlier versions carry on as they are.

### Added

- Translations: German, Dutch, French, Spanish, Brazilian Portuguese and Simplified Chinese
- Item tag `ashfalls:ash_masks`: with a datapack, masks from other mods can keep Ash Lung away too

### Fixed

- NeoForge 26.x: with Sodium installed, ash fog covers the land again. Before, only the sky and mobs turned grey, and you could see as far as on a clear day

## 1.2.1

### Changed

- New mod icon: a lantern in the ash. The mod plays exactly like 1.2.0

## 1.2.0

Update the server and every client together. Worlds and settings from 1.0 and 1.1 carry on as they are.

### Added

- Lanterns, torches, campfires, candles and jack o'lanterns glow in ash fog
- Setting `lantern_glow` changes how strong the glow is or turns it off
- Block tag `ashfalls:glows_in_fog` for datapacks and other mods

## 1.1.0

Update the server and every client together. Worlds and settings from 1.0 carry on as they are.

### Added

- Grass and leaves turn grey while ash falls and recover over 2 days
- Ash Vane: points into the wind and gives a redstone signal before a storm
- Ashen Cloak: mobs notice you from 30% less far during a storm
- Potash: a fertiliser smelted from Ash Piles that works twice on Ashen Farmland
- Ashen Plaster, plain or with oak, spruce or dark oak beams in two patterns
- Smoked Glass and Smoked Glass Panes
- `/ashfall warn <tier>` announces a storm that then starts by itself
- Settings `foliage_recovery_days`, `ashen_cloak_stealth` and `grey_foliage`

### Changed

- The license is now MIT
- Ripening a crop with bone meal uses up a harvest of Ashen Farmland. Before, bone meal kept the soil rich forever

## 1.0.0

First release: ash storms in three tiers, ash layers, Ashen Farmland, Withered Crops, Ash Lung, the Cloth Mask and Ash Bricks.
