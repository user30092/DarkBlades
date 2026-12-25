# World generation

## Biome registry
Seven biomes are registered and added to Forge biome pools. This remains an integration with the default 1.12.2 biome provider, not a custom world type/provider. Existing chunks are not retroactively changed.

## Native terrain materials
Five native blocks with ItemBlock entries, blockstates, block models and item models are registered:
- Dead Soil — Dead Forest and Ancient Thicket.
- Marsh Mud — Black Marsh.
- Ashstone — Ashen Wastes and its boulders.
- Darkstone — Cursed Mountains and its boulders.
- Froststone — Frostlands.
The first model pass temporarily reuses a vanilla stone texture. Dedicated DarkBlades texture assets and connected surface variants remain.

## Natural features
The server-side Overworld generator creates branching dead trees and dead bushes in Dead Forest, leafy trees in Ancient Thicket, sparse trees in Black Marsh, ashstone boulders in Ashen Wastes and darkstone boulders in Cursed Mountains. Forgotten Plains and Frostlands await dedicated feature sets.

## Ruins
Rare 7x7 stone ruins may appear in Dead Forest, Forgotten Plains and Ancient Thicket. The complete footprint is checked for biome continuity, level terrain, supported ground and vertical clearance before placement. The footprint remains inside its candidate chunk. Loot, spawners, larger structures and configurable spacing remain future work.

## Pending work
A custom world type/provider, regional distribution, roads, villages, crypts, shrines, bridges, fortresses, loot tables, dedicated textures and in-game validation are still pending.
