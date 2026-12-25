# World generation

## World preset and regional biome provider
The selectable DarkBlades world type uses a seed-based Voronoi region provider. Regions are large contiguous areas selected deterministically from the world seed and region coordinates. Dead Forest and Ancient Thicket receive slightly higher regional weights. The provider implements biome lookup, generation arrays, viability checks and biome-position search.

## Biomes and materials
Seven biomes are registered. Five native terrain blocks are available: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. Blockstates and models currently use a temporary vanilla stone texture; dedicated art remains.

## Natural features
Dead Forest has branching dead trees and dead bushes; Ancient Thicket has leafy trees; Black Marsh has sparse trees; Ashen Wastes and Cursed Mountains have matching boulder clusters. Forgotten Plains and Frostlands still need dedicated feature passes.

## Structures and loot
- Small 7x7 stone ruins may appear in Dead Forest, Forgotten Plains and Ancient Thicket. Their full footprint is validated before placement and remains inside one chunk. Chests use dark:chests/ruins.
- Compact crypt landmarks may appear in Dead Forest and Cursed Mountains. They use a 5x5 footprint and a separate dark:chests/crypt loot table.
- Both generators validate biome continuity, near-level terrain, supported ground and vertical clearance before placing blocks.

## Remaining Phase 02 work
Roads, villages, shrines, bridges, fortresses, dedicated terrain textures, Forgotten Plains/Frostlands feature passes, structure spacing controls and in-game validation remain.
