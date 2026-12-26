# Phase 10 — DarkBlades Tall World Engine

Status: capability persistence, initial tall terrain data generation and custom snapshot/delta transport implemented; vanilla Chunk section replacement, tall gameplay and rendering remain outstanding.

## Target contract

- Minecraft 1.12.2 / Forge 14.23.5.2861 / Java 8 / Gradle 5.6.4.
- DarkBlades dimensions 71, 72 and 73: Y=0..383; 24 sections.
- Overworld and unrelated dimensions remain vanilla-height.
- CubicChunks remains mandatory until all acceptance gates pass.

## Subphases and exit gates

### 10.1 — Research and architecture
- [x] Inspect repository build, entry point, dimension registration, provider, generator, metadata and current CubicChunks integration.
- [x] Verify key 1.12.2 Chunk, ExtendedBlockStorage, World, WorldProvider, ViewFrustum and Forge chunk-data/coremod API surfaces against 1.12.2 documentation.
- [x] Record architecture, storage, network, rendering and lighting contracts.
- [ ] Inspect exact Forge 14.23.5.2861 bytecode and descriptors for every proposed patch before implementing a transformer.

### 10.2 — Coordinate and dimension foundation
- [x] Add canonical 0..384-exclusive constants and checked Y/section conversions.
- [x] Add explicit dimension policy for IDs 71–73.
- [ ] Add runtime configuration and dimension capability/handshake.
- [ ] Add tests for coordinate boundaries and section mapping.

### 10.3 — Chunk storage and lifecycle
- [x] Implement first logical 24-section adapter backed by vanilla ExtendedBlockStorage (not yet attached to Chunk).
- [x] Add section-local block-light/skylight access, validated section restoration and occupancy mask generation.
- [x] Add 256-column height map with strict versioned NBT metadata and mutation-driven updates.
- [x] Add logical chunk data owner, dirty tracking and checked chunk coordinate conversions.
- [x] Implement stable block-state section codec and persist all allocated tall sections.
- [x] Implement registry-name/property palette codec with fixed-size block-index and light arrays plus CRC32 integrity check.
- [x] Implement transactional decode, missing-registry rejection and height-map consistency validation.
- [x] Attach the logical payload to Forge Chunk capability serialization and dirty lifecycle.
- [ ] Clear the repository-wide Java 8 / stable_39 compile blockers before declaring the Phase 10 package validated.

- [x] Add explicit TallWorldAccess get/set facade and IBlockAccess adapter; TileEntity blocks are rejected until lifecycle support exists.
- [x] Connect mutations to the owning Chunk dirty flag.
- [ ] Redirect vanilla World/Chunk block access and integrate TileEntity/biome lifecycle.
- [x] Add deterministic 384-high base terrain generation into the native section layer.
- [ ] Replace vanilla ChunkProvider/ChunkPrimer assumptions with tall-aware provider and primer.
- [ ] Preserve all vanilla dimension behavior.

### 10.4 — Persistence
- [ ] Finalize versioned codec, checksums, bounded decode and atomic replacement.
- [ ] Integrate save/load without mutating Overworld NBT.
- [ ] Test restart and corrupted/unknown versions.

### 10.5 — World API and gameplay
- [ ] Audit World/WorldServer bounds, collision, spawn, precipitation, scheduled ticks and dimension travel.
- [ ] Update DarkBlades generators to generate throughout the vertical volume where designed.

### 10.6 — Lighting
- [ ] Implement sky/block light arrays and incremental propagation.
- [ ] Test vertical and cross-chunk boundaries.

### 10.7 — Network
- [x] Add full tall-chunk snapshot on ChunkWatchEvent and server-authoritative block-state delta packets.
- [ ] Implement protocol handshake, section/light/TileEntity deltas and revision ordering.
- [ ] Validate malformed packet rejection and server authority.

### 10.8 — Client rendering
- [ ] Implement 24-section frustum/render indexing and TileEntity bounds.
- [ ] Verify vertical movement, culling and performance.

### 10.9 — Realm rollout
- [ ] Enable one test dimension first, then all three.
- [ ] Test portal travel, save/reload and mixed vanilla/tall dimension sessions.

### 10.10 — Remove CubicChunks
- [ ] Only after runtime acceptance: remove required-after metadata and mcmod.info dependency.
- [ ] Update README and installation/integration docs.
- [ ] Verify no API imports or runtime references remain.

## Current repository facts

DarkDimensions registers IDs 71–73. DarkDimensionProvider still extends WorldProviderSurface. DarkRealmWorldGenerator is a legacy IWorldGenerator and uses World.getHeight to find a surface; it is not a volume generator. CubicChunks is required in @Mod and mcmod.info, while build.gradle has no explicit CubicChunks dependency declaration.

## Validation policy

Per user instruction, do not use GitHub Actions or run build/tests during this coding stage. Do not describe the project as supporting playable 384-block worlds until the end-to-end gates above pass. Consolidated debugging is explicitly deferred.
