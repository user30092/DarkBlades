# World generation

## World preset
A selectable DarkBlades world type is registered under the name DarkBlades. It uses the Forge 1.12.2 biome-provider integration and DarkBlades biome pools; a fully custom regional biome provider and terrain generator are still future work.

## Biome registry
Seven biomes are registered and added to Forge biome pools. Existing chunks are not retroactively changed.

## Native terrain materials
Five native blocks with ItemBlock entries, blockstates, block models and item models are registered: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. The first model pass temporarily reuses a vanilla stone texture; dedicated DarkBlades textures remain.

## Natural features
The server-side Overworld generator creates branching dead trees and dead bushes in Dead Forest, leafy trees in Ancient Thicket, sparse trees in Black Marsh, ashstone boulders in Ashen Wastes and darkstone boulders in Cursed Mountains. Forgotten Plains and Frostlands await dedicated feature sets.

## Ruins and loot
Rare 7x7 stone ruins may appear in Dead Forest, Forgotten Plains and Ancient Thicket. Their full footprint is validated before placement and stays inside its candidate chunk. Each ruin contains a chest using the dark:chests/ruins loot table. The first loot pool favors low-tier remains and supplies, with uncommon iron, gold nuggets and books.

## Pending work
Regional biome distribution, roads, villages, crypts, shrines, bridges, fortresses, Frostlands/Plains feature sets, dedicated textures and in-game validation remain.
