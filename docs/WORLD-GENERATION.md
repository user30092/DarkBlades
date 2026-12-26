# World generation

## World preset and regional biome provider
The selectable DarkBlades world type uses a seed-based Voronoi provider. Large contiguous regions are selected deterministically from the world seed and region coordinates. Dead Forest and Ancient Thicket have slightly higher regional weights. The provider implements biome lookup, generation arrays, viability checks and biome-position search.

## Biomes and materials
Seven biomes are registered. Five native terrain blocks are available: Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone. Five original 16x16 pixel textures are assigned to the native terrain blocks, with matching blockstates and item models. Structure-specific art is still a visual polish task; the current structures use a deliberate vanilla dark-stone palette.

## Surface strata, cave geology and biome transitions
A deterministic surface-strata pass gives Dead Forest, Ancient Thicket, Black Marsh, Ashen Wastes, Cursed Mountains and Frostlands a native top layer with a shallow biome-matched filler layer. Forgotten Plains deliberately retain grass and dirt for contrast and settlement placement. Underground, small seeded stone deposits reinforce Ashen Wastes (Ashstone), Cursed Mountains and Dead Forest (Darkstone), Frostlands (Froststone) and Black Marsh (clay). Deposits replace only natural stone and remain below the surface layer. A separate transition pass applies a narrow, irregular surface-only blend near regional borders.

## Natural features and chunk ownership
Dead Forest has branching dead trees and dead bushes; Ancient Thicket has leafy trees; Black Marsh has sparse trees; Ashen Wastes and Cursed Mountains have matching boulder clusters; Frostlands have packed-ice spires; Forgotten Plains have sparse grass tufts. Large natural-feature candidates are sampled inside a two-block safety margin of their owning chunk, so tree branches and canopies stay within that chunk. Small undergrowth attempts are also written only at positions inside their owning chunk.

## Roads and crossings
Forgotten Plains receive a seed-aligned grid of three-block-wide gravel routes. Route coordinates are derived from absolute world coordinates, so paths remain continuous across chunk borders and intersect at deterministic junctions; they stop naturally at biome boundaries. The road grid provides long-distance settlement-region connectivity without allowing a chunk generator to write into neighboring chunks. Black Marsh chunks can receive a short spruce bridge when a shallow water channel and stable banks already exist. Bridges do not create or redirect waterways and remain inside their candidate chunk.

## Structures, spacing and loot
- Small 7x7 partially collapsed ruins in Dead Forest, Forgotten Plains and Ancient Thicket use dark:chests/ruins.
- Compact crypt landmarks in Dead Forest and Cursed Mountains use dark:chests/crypt.
- Abandoned hamlets contain three small huts, a central gravel square and a loot chest. They generate in Forgotten Plains and Ancient Thicket.
- Ancient shrines appear in Ancient Thicket and Frostlands; watchtowers appear in Dead Forest, Forgotten Plains and Cursed Mountains.
- Rare compact fortresses appear in Cursed Mountains and Ashen Wastes.
- Major landmark generators share a deterministic 3x3-chunk arbitration. A local-minimum chunk wins exactly one stable structure slot, preventing multiple independent landmark generators from stacking structures at the same candidate chunk and spacing neighboring candidates.
- Hamlets, shrines, watchtowers, crypts, ruins and fortresses use separate loot tables tuned to their role.
- Structure candidates validate biome continuity, terrain slope, ground support and clearance. Their footprints stay within the candidate chunk; cross-chunk continuity is handled by coordinate-derived roads rather than unsafe structure writes.

## Remaining Phase 02 work
Fresh-world exploration, structure/vegetation visual polish, chunk-border and save/reload acceptance, and generation profiling remain. Phase 02 must not be marked complete until those runtime checks pass.
