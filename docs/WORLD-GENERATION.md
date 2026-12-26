# World generation

## World preset and regional biome provider
The selectable DarkBlades world type uses a seed-based Voronoi provider. Large contiguous regions are selected deterministically from the world seed and region coordinates. Dead Forest and Ancient Thicket have slightly higher regional weights.

## Biomes and materials
Seven biomes are registered. Native terrain includes Dead Soil, Rootbound Soil, Marsh Mud, Marshstone, Ashstone, Froststone and Darkstone. Processed families include Ashstone Bricks, Darkstone Bricks, Froststone Bricks/Tiles, Ruin Brick variants and Ancient Stone variants. Corrupted Stone marks rare corruption-themed locations.

## Surface strata, cave geology and biome transitions
Dead Forest uses Dead Soil; Ancient Thicket uses Rootbound Soil; Black Marsh uses Marsh Mud above Marshstone filler; Ashen Wastes, Cursed Mountains and Frostlands use their corresponding native rock. Underground, seeded deposits reinforce the biome palette: Ashstone, Darkstone, Froststone and Marshstone. A separate transition pass applies a narrow, irregular surface-only blend near regional borders.

## Natural features and chunk ownership
Dead Forest has branching dead trees and dead bushes; Ancient Thicket has leafy trees; Black Marsh has sparse trees; Ashen Wastes and Cursed Mountains have matching boulder clusters; Frostlands have packed-ice spires; Forgotten Plains have sparse grass tufts. Large natural-feature candidates are sampled inside a two-block safety margin of their owning chunk.

## Roads, crossings and structures
Forgotten Plains receive a seed-aligned grid of three-block-wide gravel routes. Black Marsh chunks can receive short spruce bridges over existing shallow channels.
- Ruins use intact, cracked and mossy Ruin Brick plus Ancient Stone accents.
- Crypts use Ancient Stone Bricks and weathered mossy masonry.
- Fortresses use Ashstone Bricks in Ashen Wastes and Darkstone Bricks in Cursed Mountains.
- Shrines use their dedicated ancient/frost masonry palette.
- Trial Grounds use Darkstone Bricks and Corrupted Stone as an environmental marker.

Major landmark generators share deterministic placement arbitration. Structure candidates validate biome continuity, terrain slope, ground support and clearance; footprints stay inside their candidate chunks.

## Remaining work
Fresh-world exploration, structure/vegetation visual polish, chunk-border and save/reload acceptance, and generation profiling remain. Ores, biome wood, functional crafting blocks and the full stair/slab/wall family are planned as later content packages and are not represented as implemented yet.
