# Phase 02 — World Overhaul

**Goal:** make new DarkBlades worlds recognizable through contiguous regions, native terrain materials, biome-specific natural features and discoverable landmarks.

## Biomes
- Dead Forest — dead soil, branching dead trees, dead bushes, ruins and watchtowers.
- Black Marsh — marsh mud, sparse trees and occasional wooden crossings over existing channels.
- Ashen Wastes — ashstone ground and ashstone outcrops.
- Forgotten Plains — open grassland, abandoned hamlets and gravel tracks.
- Cursed Mountains — darkstone terrain, boulder clusters, crypts, watchtowers and rare fortresses.
- Frostlands — froststone ground, packed-ice spires and isolated shrines.
- Ancient Thicket — dead soil, dense leafy trees, shrines and abandoned hamlets.

## World selection and biome distribution
- Register a selectable DarkBlades world preset.
- Use deterministic, seed-based Voronoi regions for large contiguous biome areas.
- Implement biome lookup, generation-array queries, viability checks and biome-position search.
- Keep region selection stable for a given world seed.

## Native terrain materials
- Register Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone.
- Register matching ItemBlock entries and model/blockstate resources.
- Replace temporary vanilla biome surfaces with native block states.
- Replace transitional placeholder textures with dedicated DarkBlades art before release.

## Natural generation
- Dead Forest: branching dead trees and dead bushes.
- Ancient Thicket: leafy trees.
- Black Marsh: sparse trees.
- Ashen Wastes and Cursed Mountains: matching rock outcrops.
- Frostlands: packed-ice spires.
- Forgotten Plains: sparse grass tufts and gravel tracks.
- Generation is server-side and uses chunk-local random sources.

## Structures and exploration
- Small 7x7 stone ruins in Dead Forest, Forgotten Plains and Ancient Thicket.
- Compact crypt landmarks in Dead Forest and Cursed Mountains.
- Abandoned hamlets with three huts in Forgotten Plains and Ancient Thicket.
- Ancient shrines in Ancient Thicket and Frostlands.
- Watchtowers in Dead Forest, Forgotten Plains and Cursed Mountains.
- Wooden bridges can cross existing shallow Black Marsh channels.
- Rare compact fortresses can appear in Cursed Mountains and Ashen Wastes.
- Separate ruin and crypt loot tables; new landmarks reuse existing tables pending dedicated loot balancing.
- Structures validate biome continuity, ground support, slope and vertical clearance. New hamlets, shrines, towers and fortresses are constrained to their candidate chunk.

## Remaining implementation
- Add multi-chunk fortifications and settlement-to-settlement road links.
- Add dedicated terrain and vegetation textures; current block models still use transitional vanilla textures.
- Add biome transition blending and surface strata.
- Add structure spacing/overlap arbitration and weighted regional landmark density.
- Add runtime diagnostics, fresh-world generation tests and profiling.

## Acceptance criteria
- New worlds expose the DarkBlades world preset and all seven biomes.
- Same seed produces reproducible regional biome assignment.
- Chunk-contained structures never write outside their candidate chunk.
- Loot tables resolve and populate the correct structure chests.
- Chunk borders, save/reload and generation performance are checked in fresh worlds.
- No phase is marked complete based only on source code or CI compilation.
