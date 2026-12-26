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
