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
