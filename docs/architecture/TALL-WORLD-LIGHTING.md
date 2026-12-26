# Tall World Lighting

Status: the logical 24-section light store, budgeted per-tick rebuild solver, horizontal boundary reconciliation and scheduler lifecycle are implemented. Vanilla light-query integration, renderer integration and runtime validation remain outstanding.

## Solver

TallLightingEngine creates a resumable RelightJob for one loaded chunk. The job advances through explicit stages:

1. Clear stale logical block-light and skylight values.
2. Recompute direct skylight top-down for every X/Z column, beginning at Y=383 and attenuating by the actual block opacity.
3. Seed block light from each block state's emission.
4. Import light from the four horizontal neighboring chunks, but only when those chunks are already loaded.
5. Propagate skylight and block light with separate breadth-first queues through all 24 vertical sections.

Opaque blocks stop incoming propagation. Other blocks attenuate light by their opacity, with a minimum loss of one for lateral/indirect propagation. Emitting blocks still seed their own block-light value.

## Tick budgeting and scheduling

TallLightingEvents retains the active job's cursor and propagation queues across world ticks. Each world receives a budget of 4096 voxel/queue operations per END tick; a queue node examines at most six adjacent cells. This bounds the solver's work per tick rather than rebuilding an entire chunk synchronously.

Jobs are coalesced by chunk coordinate. Chunk load, terrain generation, high-Y block mutation, and client snapshot/delta receipt enqueue relighting. An active job is cancelled if its chunk unloads; a later chunk-load event schedules a fresh pass. Pending and active scheduler state is cleared on world unload.

At job start, the four horizontal border light planes are fingerprinted. At completion, changed borders enqueue only the corresponding neighbors. This lets light changes converge across loaded chunk boundaries without unconditional neighbor ping-pong. Unloaded chunks are never force-loaded by the solver.

## Explicit query API

`TallWorldAccess.getLightFor` exposes the separate SKY/BLOCK channels, `TallWorldAccess.getCombinedLight` returns the packed IBlockAccess-compatible value, and `TallBlockAccess.getLightFor` exposes channel reads to tall-aware renderers and systems. These are opt-in APIs; they do not redirect vanilla `World.getLightFor` or the stock renderer.

## Important limitations

- The algorithm is still a budgeted full-chunk rebuild, not an incremental light-removal/reseed algorithm. It clears old light first, so a chunk can temporarily have incomplete light while the multi-tick job runs.
- A chunk save during an unfinished rebuild may persist intermediate light arrays. Chunk load schedules a new rebuild, but there is no persisted job cursor.
- Boundary reconciliation only proceeds through loaded chunks. A chunk that remains unloaded has no current light result until it is loaded.
- The scheduler's budget counts voxel and queue-node operations; it does not yet adapt to wall-clock time or memory pressure.
- Logical light values remain in DarkBlades' capability-backed parallel chunk layer. Vanilla World.getLightFor, vanilla chunk rendering, mob spawning and ordinary block queries do not automatically consume them.
- No playable 384-high world is implied.

## Validation still required

Test direct skylight, opaque roofs, translucent blocks, caves, overhangs, block-light sources and removal, opacity changes, section transitions 15/16, 255/256 and 367/368, horizontal chunk borders, save/reload during an active job, chunk unload/reload, and convergence with different chunk-load orders. Profile tick time and queue memory before enabling large-scale realms.


## Loaded-chunk query safety (2026-12-26)

TallWorldHooks now resolves light-query chunks through the provider's already-loaded lookup rather than `provideChunk`. Queries for unloaded positions return the conservative zero-light result and do not initiate chunk generation/loading as a side effect. This applies to World light, neighbor-brightness, sky visibility, direct SKY/BLOCK channel and combined-light paths. The lighting solver's own neighbor imports already followed the same loaded-only policy.

This change is source-reviewed but still needs Forge runtime verification, especially around client ChunkCache and world-unload races.
