# Tall World Lighting

Status: logical 24-section block-light/skylight storage, full-chunk rebuild propagation and deferred world-tick scheduling are implemented. Vanilla light-query integration and runtime validation remain outstanding.

## Implemented engine

TallLightingEngine rebuilds the two logical light channels for one loaded chunk:

- Clears stale block-light and skylight values across all 24 sections.
- Computes direct skylight independently for each X/Z column, beginning at Y=383 and attenuating through the actual block opacity. Opaque blocks stop the direct beam.
- Seeds block light from each block state's emission value.
- Uses separate breadth-first queues for skylight and block light. Propagation crosses section boundaries (including Y=15/16, 255/256 and 367/368) and attenuates by the target block's opacity, with a minimum attenuation of one.
- Uses already-loaded horizontal neighbors as boundary sources. It never requests an unloaded neighbor chunk.
- Marks the owning chunk dirty after the complete rebuild.

TallLightingEvents schedules chunk rebuilds on chunk load and processes at most one queued chunk per world tick. A block mutation through TallWorldAccess queues its own chunk and its four horizontal neighbors. The client also runs the scheduler so its logical light data can be reconciled after chunk snapshots and block deltas.

## Scope and limitations

This is a full logical chunk rebuild, not yet a fine-grained incremental remove/reseed algorithm. Large or densely lit chunks can still make a tick expensive; the scheduler limits the number of chunks per tick but does not yet budget individual queue operations.

The engine propagates within one chunk and imports light from loaded horizontal neighbors. It does not force-load missing chunks, and it does not yet run a reverse boundary reconciliation when a neighboring chunk's light changes later. Chunk load and mutation scheduling provide the first reconciliation pass, not a proof of globally converged light across arbitrary load orders.

The arrays are still stored in DarkBlades' capability-backed parallel chunk layer. Vanilla World.getLightFor, vanilla rendering, mob spawning and block updates do not automatically use this light data. No playable 384-high world is implied.

## Validation still required

Test full-dark columns, open-sky columns, caves, overhangs, block-light sources, source removal, opacity changes, section transitions 15/16, 255/256, 367/368, chunk borders, save/reload and incremental relight after chunk arrival. Performance profiling is also required before enabling large-scale realm generation.
