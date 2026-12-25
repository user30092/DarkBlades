# Phase 02 — World Overhaul

**Goal:** make new DarkBlades worlds recognizable through contiguous regions, native terrain materials, biome-specific natural features and discoverable landmarks.

## Biomes
- Dead Forest — dead soil, branching dead trees, dead bushes and rare ruins.
- Black Marsh — marsh mud and sparse trees.
- Ashen Wastes — ashstone ground and ashstone outcrops.
- Forgotten Plains — open grassland and chunk-aligned gravel tracks.
- Cursed Mountains — darkstone terrain, boulder clusters and crypt landmarks.
- Frostlands — froststone ground and packed-ice spires.
- Ancient Thicket — dead soil, dense leafy trees and shrine/ruin sites.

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
- All generation is server-side and must remain seed-deterministic.

## Structures and exploration
- Small ruins in Dead Forest, Forgotten Plains and Ancient Thicket.
- Compact crypt landmarks in Dead Forest and Cursed Mountains.
- Separate loot tables for ruins and crypts.
- Planned next landmarks: shrines, watchtowers, bridges, settlements and larger fortifications.
- Structure placement validates biome, ground, slope, clearance and chunk footprint before writing.

## Remaining implementation
- Add more landmarks and settlement/road connections.
- Add dedicated terrain textures and biome vegetation assets.
- Add structure spacing and overlap controls.
- Improve regional transitions and biome-specific surface decoration.
- Add runtime diagnostics and world-generation profiling.

## Acceptance criteria
- New worlds expose the DarkBlades world preset and all seven biomes.
- Same seed produces reproducible regional biome assignment.
- Structures do not write outside their intended chunk footprint.
- Loot tables resolve and populate the correct structure chests.
- Chunk borders, save/reload and generation performance are checked in fresh worlds.
- No phase is marked complete based only on source code or CI compilation.
