# Phase 02 — World Overhaul

**Goal:** make new DarkBlades worlds recognizable through contiguous regions, native terrain materials, biome-specific natural features and discoverable landmarks.

## Biomes
- Dead Forest — dead soil, branching dead trees, dead bushes, fungal undergrowth, scattered fallen timber and darkstone cave formations.
- Black Marsh — marsh mud, sparse trees, mushrooms, reeds, occasional driftwood, clay cave formations and wooden crossings over shallow channels.
- Ashen Wastes — ashstone ground, dry shrubs, ashstone outcrops and ashstone cave formations.
- Forgotten Plains — open grassland, wild grass, flowers, abandoned hamlets and a seed-aligned gravel road network.
- Cursed Mountains — darkstone terrain, boulder clusters, darkstone cave formations, crypts, watchtowers and rare fortresses.
- Frostlands — froststone ground, packed-ice spires, froststone cave formations and snow cover.
- Ancient Thicket — dead soil, dense leafy trees, tall grass, mushrooms, fallen timber, shrines and abandoned hamlets.

## World selection and biome distribution
- Selectable DarkBlades world type.
- Deterministic, seed-based Voronoi regions.
- Biome lookup, generation-array queries, viability checks and biome-position search.

## Native terrain and structure materials
- Dead Soil, Marsh Mud, Ashstone, Froststone, Darkstone and original Ruin Brick.
- ItemBlock entries, explicit client inventory-model bindings, blockstates, item models and original pixel textures.
- Ruin Brick is used in ruins, crypts and shrine masonry; other structures retain contrasting stone palettes.
- Deterministic per-column surface caps and 2–5 block shallow filler strata for non-plains biomes.
- Seeded underground geology deposits reinforce the Ashen Wastes, Cursed Mountains, Dead Forest, Frostlands and Black Marsh palettes.
- Plains retain their grass surface for contrast and settlement placement.

## Natural generation
- Dead Forest: branching dead trees, dead bushes, sparse mushrooms, fallen trunks and darkstone cave teeth.
- Ancient Thicket: leafy trees with uneven low branches, tall grass, mushrooms and fallen timber.
- Black Marsh: sparse trees, mushrooms, reeds, occasional driftwood, clay cave formations and shallow-channel bridges.
- Ashen Wastes and Cursed Mountains: matching rock outcrops, sparse dry vegetation and biome-colored cave formations.
- Frostlands: packed-ice spires, sparse snow cover and froststone cave formations.
- Ground-cover patches add podzol and fungal soil in forests, clay in marshes, gravelly scars in wastes and mountains, coarse dirt in plains, and snow flecks in Frostlands. Patches are irregular, biome-checked and chunk-confined.
- Forgotten Plains: grass tufts, occasional flowers and a seed-aligned, chunk-continuous gravel road grid.
- Cave formations require a naturally enclosed stone pocket with a valid floor and ceiling; they do not replace open air, water or player-placed blocks.
- Large tree candidates, fallen-timber segments and cave formations are constrained to their owning chunk.

## Structures and exploration
- Small partially collapsed ruins, crypts, abandoned hamlets, shrines, watchtowers and rare compact fortresses.
- Ruins, crypts, hamlets, shrines, watchtowers and fortresses have separate loot tables with distinct reward profiles.
- Major structures share deterministic 3x3-chunk spacing arbitration and a single structure slot per winning chunk.
- Candidate sites validate biome continuity, ground support, slope and vertical clearance.
- Structure footprints remain within their candidate chunk; roads and biome-region transitions are continuous across chunk borders.

## Phase completion gates
- New worlds expose the DarkBlades world preset and all seven biomes.
- Same seed produces reproducible regional biome assignment and structure candidates.
- Major structures do not stack in the same chunk or appear in adjacent candidate chunks.
- Loot tables resolve and populate the correct structure chests.
- Chunk borders, save/reload and generation performance are checked in fresh worlds.
- No phase is marked complete based only on source code or CI compilation.

## Remaining runtime acceptance work
- Fresh-world exploration for all seven biomes and structure density.
- Verify surface strata do not overwrite structure footprints or player-built blocks during chunk generation.
- Check road continuity, marsh crossing placement, save/reload and chunk-border behavior.
- Profile biome queries and total generation cost on a representative world.
- Review final visual quality of generated structures and vegetation.
