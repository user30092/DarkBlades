# Tall World automated tests

The Gradle test source set uses JUnit 4.13.2. The current unit tests intentionally target
logic that does not require starting a Minecraft client or server:

- `TallWorldHeightTest`: exhaustive mapping of all 384 valid Y coordinates to section
  and local-Y coordinates, both vertical edges, and invalid input handling.
- `TallSectionMaskTest`: all 24 section bits, clearing an individual bit, and rejection
  of out-of-range bits/indices.
- `TallLightingMathTest`: light nibble clamping, minimum propagation attenuation,
  propagation through transparent/partially opaque/opaque blocks, and direct skylight.

The production lighting engine delegates these pure calculations to
`TallLightingMath`, so the tests exercise the same implementation used by the solver.

These tests do not yet simulate a Forge World, chunk neighbors, asynchronous relight jobs,
chunk save/unload during relighting, or vanilla renderer integration. Those require a
separate Forge integration-test harness and must not be inferred from these unit tests.


## Height-map persistence invariant

Tall section block states are authoritative; the 16x16 height map is a derived cache.
Chunk loading validates the serialized height-map format and bounds, then rebuilds all 256
column tops from the decoded section data. This intentionally repairs stale values from
older generated chunks instead of aborting world load. Bulk terrain/structure generation
must call `TallChunkData.rebuildHeightMapFromStorage()` after direct section writes.
A Forge runtime save/reload test is still required to verify this path against real Anvil
chunk IO and client chunk synchronization.


## Experimental 384-block vanilla bridge acceptance pass

The current coremod bridge is experimental. GitHub Actions run 604 completed `gradle --no-daemon clean build` successfully, including the unit-test task. This does not verify Mixin injection or live gameplay. Do not treat the runtime checklist below as passed until a Forge 14.23.5.2859 client and dedicated server complete it.

### Startup / transformer contract
- [ ] Start both development client and server; verify the coremod transforms World, Chunk, WorldServer, ChunkCache, ViewFrustum and RenderGlobal without a missing-target exception.
- [ ] Verify ordinary Overworld and Nether remain at their vanilla heights and retain 16 entity/render sections.
- [ ] Verify all three DarkBlades tall dimensions report 384 actual blocks and allocate 24 entity/render sections.

### Block interaction and physics
- [ ] Place, select, break and replace ordinary blocks at Y=254, 255, 256, 257, 367, 368, 382 and 383.
- [ ] Confirm Y=-1 and Y=384 are rejected without exceptions.
- [ ] Test ray tracing, collision boxes, falling, swimming and entity movement across Y=255/256 and Y=367/368 boundaries.
- [ ] Place, replace, save, reload and remove TileEntity blocks at Y=255, 256 and 383; verify invalidation, tick registration and client/server NBT synchronization.

### Rendering, light and ticking
- [ ] Confirm chunk sections 0–23 render, rebuild after a full chunk snapshot and rebuild after a completed relight job.
- [ ] Test sky and block light at section boundaries, around opaque blocks and across chunk edges.
- [ ] Confirm random-ticking blocks receive ticks in sections 0, 15, 16 and 23.
- [ ] Confirm precipitation height and spawn/height queries use tall columns.

### Entities, networking and persistence
- [ ] Spawn and move entities through all 24 vertical slices; test AABB queries and chunk unload/reload.
- [ ] Join a client while chunks are already populated; verify the 24-section snapshot is applied before/after any queued deltas without stale rollback.
- [ ] Force a revision gap in a development session; verify the client requests a snapshot and recovers.
- [ ] Save, restart and reload chunks with blocks at Y=256 and Y=383; compare block states, height maps, light and revisions.
- [ ] Repeat with two clients and verify block changes are visible to both.

No GitHub Actions, Gradle build, client launch or server launch has been run for this experimental package.


## Mixin migration additions

- [ ] Verify the embedded Mixin 0.8.5 runtime loads exactly once from the Forge coremod and darkblades.refmap.json is present in the built JAR.
- [ ] Verify every required injection reports exactly one matching target in Forge 14.23.5.2859 on both client and dedicated server.
- [ ] Verify ordinary dimensions retain their original 16-section Chunk entity array and 16-row ViewFrustum.
- [ ] Verify dimensions 71–73 receive 24 entity sections and 24 vertical RenderChunk rows.
- [ ] Exercise ChunkCache block/light reads at Y=255, 256 and 383.
- [ ] Verify server random-tick selection in sections 0, 15, 16 and 23.
- [ ] Verify TileEntity creation/removal does not duplicate entries in loadedTileEntityList and that unload/reload restores exactly one live instance.

These checks have not been run. No GitHub Actions or local Gradle build was started during this implementation pass.


- [ ] During a full tall chunk resync, verify stale high-Y client TileEntities receive onChunkUnload/invalidate and are removed from chunk/world tick lists before snapshot TileEntities are recreated.
