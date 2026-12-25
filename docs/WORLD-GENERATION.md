# World generation

## World preset
The selectable DarkBlades world type uses Forge 1.12.2 biome pools. A custom regional biome provider and terrain generator remain future work.

## Biomes and materials
Seven biomes are registered. Five native terrain blocks are available: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. Blockstates and models currently use a temporary vanilla stone texture; dedicated art remains.

## Natural features
Dead Forest has branching dead trees and dead bushes; Ancient Thicket has leafy trees; Black Marsh has sparse trees; Ashen Wastes and Cursed Mountains have matching boulder clusters. Forgotten Plains and Frostlands still need dedicated natural feature passes.

## Structures and loot
- Small 7x7 stone ruins may appear in Dead Forest, Forgotten Plains and Ancient Thicket. Their full footprint is validated before placement and remains inside one chunk. Chests use dark:chests/ruins.
- Compact sealed crypts may appear in Dead Forest and Cursed Mountains. They use a 5x5 footprint, stone-brick construction and a separate dark:chests/crypt loot table.
- Both structure generators validate biome continuity, near-level terrain, supported ground and vertical clearance before placing blocks.

## Remaining Phase 02 work
Regional biome distribution and transitions, a custom biome provider/terrain generator, roads, villages, shrines, bridges, fortresses, dedicated terrain textures, Forgotten Plains/Frostlands feature passes, structure spacing controls and in-game validation.
