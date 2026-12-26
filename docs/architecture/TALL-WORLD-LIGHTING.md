# Tall World Lighting

Status: section-local block-light/skylight storage and persistence implemented; propagation and world integration are not implemented.

## Implemented storage access

`TallChunkStorage` reads and writes the 0..15 block-light and skylight values through each section's `ExtendedBlockStorage` arrays. A dimension without skylight reports zero and rejects nonzero skylight writes. Section slots are retained even when block-empty so light-only data is not discarded. The codec persists each allocated section's nibble arrays. These methods do not calculate light, propagate changes, initialize skylight columns or notify neighboring chunks.

## Required data

Each logical section stores block light and, where the dimension has skylight, sky light. A section boundary is not a light boundary: propagation must cross all 24 sections and neighboring chunks.

## Planned algorithm

Use bounded work queues keyed by block position and light channel. For each changed source or opacity cell:
1. Recompute the local emission/opacity contribution.
2. Remove stale propagated values when a source is removed or opacity increases.
3. Re-seed affected neighbors and propagate attenuated values.
4. Continue through section and chunk edges, scheduling unavailable neighboring chunks for reconciliation after load.
5. Mark only changed render sections and chunk light state dirty.

Skylight requires a separate vertical column pass and lateral propagation. The initial top-of-world sky source must be computed from the actual highest occluding block for each X/Z column; it must not blindly assign 15 to every cell.

## Vanilla integration constraints

Chunk in Forge 1.12.2 owns getLightFor/setLightFor, height map, skylight map generation, neighbor-gap checks and relight bookkeeping. World exposes getLightFor and neighbor-light queries. A correct replacement must audit direct calls and private helpers, not only override WorldProvider.

## Validation

Test full-dark columns, open-sky columns, caves, overhangs, block-light sources, source removal, opacity changes, section transitions 15/16, 255/256, 367/368, chunk borders, save/reload and incremental relight after chunk arrival.

## Outstanding

No custom light arrays or propagation queue are implemented. Do not claim lighting support above Y=255.
