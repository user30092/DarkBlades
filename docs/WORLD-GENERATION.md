# World generation

## World preset and regional biome provider
The selectable DarkBlades world type uses a seed-based Voronoi provider. Large contiguous regions are selected deterministically from the world seed and region coordinates. Dead Forest and Ancient Thicket have slightly higher regional weights. The provider implements biome lookup, generation arrays, viability checks and biome-position search.

## Biomes and materials
Seven biomes are registered. Five native terrain blocks are available: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. Blockstates and models currently use a temporary vanilla stone texture; dedicated art remains.

## Biome transitions\nA deterministic surface-only transition pass samples cardinal neighboring regions and applies a narrow, irregular material band near biome borders. It only replaces recognized natural top blocks in the current chunk; it does not carve terrain or write into neighboring chunks. Transition palettes use clay at marsh edges, gravel at frost edges, stone at ash/mountain edges and coarse dirt at forest edges.\n\n## Natural features
Dead Forest has branching dead trees and dead bushes; Ancient Thicket has leafy trees; Black Marsh has sparse trees; Ashen Wastes and Cursed Mountains have matching boulder clusters; Frostlands have packed-ice spires; Forgotten Plains have sparse grass tufts.

## Roads and crossings
Forgotten Plains chunks can receive a chunk-aligned, three-block-wide gravel track. Black Marsh chunks can receive a short spruce bridge when a shallow water channel and stable banks already exist. Bridges do not create or redirect waterways and remain inside their candidate chunk.

## Structures, spacing and loot
- Small 7x7 stone ruins in Dead Forest, Forgotten Plains and Ancient Thicket use dark:chests/ruins.
- Compact crypt landmarks in Dead Forest and Cursed Mountains use dark:chests/crypt.
- Abandoned hamlets contain three small huts, a central gravel square and a loot chest. They generate in Forgotten Plains and Ancient Thicket.
- Ancient shrines appear in Ancient Thicket and Frostlands; watchtowers appear in Dead Forest, Forgotten Plains and Cursed Mountains.
- Rare compact fortresses appear in Cursed Mountains and Ashen Wastes.
- Major landmark generators share a deterministic 3x3-chunk arbitration. A local-minimum chunk wins exactly one stable structure slot, preventing multiple independent landmark generators from stacking structures at the same candidate chunk and spacing neighboring candidates.
- Hamlet, shrine, tower and fortress chests currently reuse one of the existing loot tables pending balancing.
- New structures validate local biome continuity, terrain slope, ground support and clearance. Their footprints stay within the candidate chunk.

## Structure-specific loot\nHamlets, shrines, watchtowers and fortresses now use separate loot tables tuned to their role: basic provisions, arcane relics, scouting supplies and rare fortress valuables.\n\n## Remaining Phase 02 work
Dedicated terrain/vegetation textures, regional transition blending, multi-chunk fortifications and road links, and in-game validation remain.
