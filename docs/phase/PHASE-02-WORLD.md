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
- Selectable DarkBlades world type.
- Deterministic, seed-based Voronoi regions.
- Biome lookup, generation-array queries, viability checks and biome-position search.

## Native terrain materials
- Dead Soil, Marsh Mud, Ashstone, Froststone and Darkstone.
- ItemBlock entries and model/blockstate resources.
- Dedicated textures and final surface strata remain outstanding.

## Natural generation
- Dead Forest: branching dead trees and dead bushes.
- Ancient Thicket: leafy trees.
- Black Marsh: sparse trees and occasional shallow-channel bridges.
- Ashen Wastes and Cursed Mountains: matching rock outcrops.
- Frostlands: packed-ice spires.
- Forgotten Plains: sparse grass tufts and a seed-aligned, chunk-continuous gravel road grid.

## Structures and exploration
- Small ruins, crypts, abandoned hamlets, shrines, watchtowers and rare compact fortresses.
- Ruins, crypts, hamlets, shrines, watchtowers and fortresses have separate loot tables with distinct reward profiles.
- Major structures share deterministic 3x3-chunk spacing arbitration and a single structure slot per winning chunk.
- Candidate sites validate biome continuity, ground support, slope and vertical clearance.
- Chunk-contained structures do not intentionally write beyond their candidate chunk.

## Remaining implementation
- Dedicated terrain, vegetation and structure textures.
- Surface transition bands at regional borders; deeper surface strata remain outstanding.
- Multi-chunk fortifications and settlement-to-settlement road links.
- Better structure distribution tuning and biome-specific loot.
- Runtime diagnostics, fresh-world generation tests and profiling.

## Acceptance criteria
- New worlds expose the DarkBlades world preset and all seven biomes.
- Same seed produces reproducible regional biome assignment and structure candidates.
- Major structures do not stack in the same chunk or appear in adjacent candidate chunks.
- Loot tables resolve and populate the correct structure chests.
- Chunk borders, save/reload and generation performance are checked in fresh worlds.
- No phase is marked complete based only on source code or CI compilation.
