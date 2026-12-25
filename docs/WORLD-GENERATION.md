# World generation

## World preset and regional biome provider
The selectable DarkBlades world type uses a seed-based Voronoi provider. Large contiguous regions are selected deterministically from the world seed and region coordinates. Dead Forest and Ancient Thicket have slightly higher regional weights. The provider implements biome lookup, generation arrays, viability checks and biome-position search.

## Biomes and materials
Seven biomes are registered. Five native terrain blocks are available: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. Five original 16x16 pixel textures are assigned to the native terrain blocks, with matching blockstates and item models. Structure-specific art is still a visual polish task; the current structures use a deliberate vanilla dark-stone palette.

## Surface strata and biome transitions
A deterministic surface-strata pass gives Dead Forest, Ancient Thicket, Black Marsh, Ashen Wastes, Cursed Mountains and Frostlands a native top layer with a shallow biome-matched filler layer. Forgotten Plains deliberately retain grass and dirt for contrast and settlement placement. A separate transition pass applies a narrow, irregular surface-only blend near regional borders. The transition pass uses the nearest sampled cardinal biome so its material choice corresponds to the sampled edge, and it performs fewer biome lookups than the earlier multi-pass implementation.

## Natural features
Dead Forest has branching dead trees, dead bushes and sparse mushrooms; Ancient Thicket has leafy trees, tall grass and mushrooms; Black Marsh has sparse trees, mushrooms and reeds; Ashen Wastes and Cursed Mountains have matching boulder clusters and sparse dry vegetation; Frostlands have packed-ice spires and sparse snow cover; Forgotten Plains have grass tufts and occasional flowers. Natural-feature attempts are confined to the chunk currently being populated.

## Roads and crossings
Forgotten Plains receive a seed-aligned grid of three-block-wide gravel routes. Route coordinates are derived from absolute world coordinates, so paths remain continuous across chunk borders and intersect at deterministic junctions; they stop naturally at biome boundaries. The road grid provides long-distance settlement-region connectivity without allowing a chunk generator to write into neighboring chunks. Black Marsh chunks can receive a short spruce bridge when a shallow water channel and stable banks already exist. Bridges do not create or redirect waterways and remain inside their candidate chunk.

## Structures, spacing and loot
- Small 7x7 stone ruins in Dead Forest, Forgotten Plains and Ancient Thicket use dark:chests/ruins.
- Compact crypt landmarks in Dead Forest and Cursed Mountains use dark:chests/crypt.
- Abandoned hamlets contain three small huts, a central gravel square and a loot chest. They generate in Forgotten Plains and Ancient Thicket.
- Ancient shrines appear in Ancient Thicket and Frostlands; watchtowers appear in Dead Forest, Forgotten Plains and Cursed Mountains.
- Rare compact fortresses appear in Cursed Mountains and Ashen Wastes.
- Major landmark generators share a deterministic 3x3-chunk arbitration. A local-minimum chunk wins exactly one stable structure slot, preventing multiple independent landmark generators from stacking structures at the same candidate chunk and spacing neighboring candidates.
- Hamlets, shrines, watchtowers, crypts, ruins and fortresses use separate loot tables tuned to their role.
- New structures validate local biome continuity, terrain slope, ground support and clearance. Their footprints stay within the candidate chunk; cross-chunk continuity is handled by coordinate-derived roads rather than unsafe structure writes.

## Remaining Phase 02 work
Fresh-world exploration, structure/vegetation visual polish, chunk-border and save/reload acceptance, and generation profiling remain. Phase 02 must not be marked complete until these runtime checks pass.
