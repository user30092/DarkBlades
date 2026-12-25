# World generation

## World preset and regional biome provider
The selectable DarkBlades world type uses a seed-based Voronoi provider. Large contiguous regions are selected deterministically from the world seed and region coordinates. Dead Forest and Ancient Thicket have slightly higher regional weights. The provider implements biome lookup, generation arrays, viability checks and biome-position search.

## Biomes and materials
Seven biomes are registered. Five native terrain blocks are available: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. Blockstates and models currently use a temporary vanilla stone texture; dedicated art remains.

## Natural features
Dead Forest has branching dead trees and dead bushes; Ancient Thicket has leafy trees; Black Marsh has sparse trees; Ashen Wastes and Cursed Mountains have matching boulder clusters; Frostlands have packed-ice spires; Forgotten Plains have sparse grass tufts.

## Roads
Forgotten Plains chunks can receive a chunk-aligned, three-block-wide gravel track. The path is placed only where the local surface remains in Forgotten Plains.

## Structures and loot
- Small 7x7 stone ruins may appear in Dead Forest, Forgotten Plains and Ancient Thicket. Their full footprint is validated before placement and remains inside one chunk. Chests use dark:chests/ruins.
- Compact crypt landmarks may appear in Dead Forest and Cursed Mountains. They use a 5x5 footprint and a separate dark:chests/crypt loot table.
- Abandoned hamlets contain three small huts, a central gravel square and a loot chest. They generate in Forgotten Plains and Ancient Thicket.
- Ancient shrines appear in Ancient Thicket and Frostlands; watchtowers appear in Dead Forest, Forgotten Plains and Cursed Mountains.
- New structures validate local biome continuity, terrain slope, ground support and clearance before placement. Their footprints stay within the candidate chunk.
- Hamlet, shrine and tower chests currently reuse dark:chests/ruins.

## Remaining Phase 02 work
Bridges and multi-chunk fortifications, dedicated terrain/vegetation textures, regional transition blending, structure spacing arbitration and in-game validation remain.
