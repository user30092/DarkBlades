# DarkBlades Tall World Engine

Status: source-level vanilla integration is implemented through Mixin; not yet runtime-validated or a playable height extension.
Target: Minecraft 1.12.2, Forge 14.23.5.2859, Java 8, Gradle 5.6.4, ForgeGradle 3.x.

## Goals and invariants

- Dimensions 71 (Abyss), 72 (Ashen Limit) and 73 (Forgotten Kingdom): block Y in [0, 384), 24 sections of 16 blocks.
- Vanilla Overworld and unrelated dimensions retain vanilla height and storage semantics.
- Section index is (Y - minY) >> 4; local Y is (Y - minY) & 15.
- Y=383 is valid; Y=384 is not.
- CubicChunks is not a runtime dependency; the native Tall World engine is the sole development target. The engine remains experimental until integrated client/server acceptance passes.

## Repository findings (main, inspected 2026-12-26)

- build.gradle targets Forge 1.12.2-14.23.5.2861, stable_39 mappings and Java 8; ForgeGradle 3.x is used.
- DarkDimensions registers stable dimension IDs 71–73.
- DarkDimensionProvider extends WorldProviderSurface and currently uses vanilla provider behavior.
- DarkRealmWorldGenerator is an IWorldGenerator pass that samples a surface position using World.getHeight; it does not generate a volume across all 24 vertical sections.
- DarkWorldGeneration registers legacy IWorldGenerator passes, not a cube-native terrain pipeline.
- DarkBlades.java and mcmod.info no longer declare CubicChunks. README and the legacy integration guide identify the native engine as the sole target.
- build.gradle has no CubicChunks Maven dependency. There are no intended runtime API imports.

## Vanilla/Forge constraints verified against 1.12.2 Javadocs

### Chunk and section storage

Chunk exposes getBlockStorageArray()/setStorageArrays(ExtendedBlockStorage[]), getBlockState, setBlockState, getLightFor/setLightFor, getHeight/getHeightValue, getTopFilledSegment, read(PacketBuffer, int, boolean), and its own height/light bookkeeping. ExtendedBlockStorage owns a BlockStateContainer plus block-light and optional sky-light nibble arrays; its constructor takes a section base Y and a skylight flag. Allocating 24 ExtendedBlockStorage instances does not update every caller that assumes 16 sections, nor height maps, packet masks, lighting, world bounds or rendering.

### World and provider

World exposes getActualHeight(), block access and light access. WorldProvider supplies dimension-level behavior, but a provider override alone cannot expand Chunk storage or the network/render pipeline. Existing providers inherit vanilla 256-block assumptions in multiple paths.

### Persistence

Forge ChunkDataEvent.Load and ChunkDataEvent.Save expose the chunk NBTTagCompound and run in the chunk load/save pipeline. They are suitable for versioned auxiliary data, but cannot by themselves replace vanilla section storage, height maps, lighting, entity/tile-entity lifecycle or chunk read/write logic. ChunkDataEvent.Load fires during ChunkIOProvider.syncCallback; expensive decoding and world mutation must not run unsafely on asynchronous work.

### Coremod entry point

Forge 1.12.2 exposes IFMLLoadingPlugin. DarkBladesLoadingPlugin now bootstraps embedded SpongePowered Mixin 0.8.5 and registers darkblades.mixins.json. The legacy ASM transformer has been removed. Mixin AP/refmap packaging and actual client/server injection application remain unverified.

## Proposed architecture

1. Coordinate contract in world.tall: constants, dimension registry and checked conversion helpers. Implemented in this foundation package.
2. Chunk storage adapter: 24 logical sections with block and section-local light access, height-map metadata, validated section restoration and dirty tracking. Implemented as a Forge Chunk capability; it remains parallel to vanilla Chunk storage.
3. Chunk lifecycle bridge: capability attachment, NBT persistence, explicit tall access API and watch/delta synchronization are implemented. Mixin routes the principal World, Chunk and ChunkCache access paths through the tall capability. Preserve vanilla paths outside IDs 71–73.
4. Save format: versioned per-chunk compound under a namespaced key; checksums and fail-closed validation. Preserve original vanilla NBT untouched.
5. Network: custom dimension handshake and chunk-section payloads with strict bounds, dimension identity, version and length validation.
6. Lighting: vertical light storage and propagation queue, including cross-section and cross-chunk edges.
7. Rendering: render-section enumeration and frustum integration on client only.
8. Generation: tall-aware primer and deterministic 3D terrain stages; legacy IWorldGenerator structures remain surface/population passes until migrated.
9. Dimension rollout: enable one test dimension first, then all three after save/network/light/render coverage.
10. Dependency retirement: completed at the metadata level by user decision; native-engine completeness and runtime acceptance remain outstanding.

## Vanilla integration touch points (Mixin targets; runtime descriptors still require validation)

- net.minecraft.world.chunk.Chunk: storage array, block access, height map, skylight propagation, light lookup, serialization and packet read/write.
- net.minecraft.world.World and WorldServer: bounds, block/light access, height and scheduled updates.
- net.minecraft.world.chunk.ChunkPrimer and chunk providers: generation bounds and construction.
- net.minecraft.world.chunk.storage.AnvilChunkLoader: save/load integration; Forge chunk data events are auxiliary hooks only.
- net.minecraft.network.play.server.SPacketChunkData and client chunk handler: section mask and payload format.
- net.minecraft.client.renderer.ViewFrustum, RenderGlobal and RenderChunk: vertical render-section count and culling. Client-only.
- Entity collision uses world block queries and bounding boxes, but spawn/height/precipitation queries and tracking need a separate fixed-height audit.

The tall storage layer now includes `TallChunkStorage`, `TallChunkData`, `TallHeightMap`, `TallChunkPos`, `TallSectionMask`, `TallChunkSectionCodec`, `TallChunkCapability`, `TallWorldAccess` and `TallBlockAccess`. The capability is attached to Forge Chunk instances in dimensions 71–73 and participates in the chunk capability NBT lifecycle. A deterministic TallTerrainGenerator fills the native layer across Y=0..383. Custom full-chunk snapshots and block-state deltas are registered. TallChunkData remains parallel to vanilla Chunk's 16-entry block section array, but Mixin now routes World/Chunk/ChunkCache block and light facade calls, server random ticks and client render-section indexing to the 24-section model. Full lighting, TileEntity, entity and packet integration still require runtime validation.

This list is an integration audit, not a claim that every class must be modified. Prefer vanilla APIs where sufficient and narrowly scoped, dimension-gated Mixins for unavoidable fixed-height assumptions.

## Compatibility and failure policy

- Never reinterpret a pre-existing vanilla chunk as tall data.
- Reject unknown storage versions, invalid section counts, truncated arrays and invalid Y values with diagnostics; do not silently clamp or discard.
- Do not mutate dimension 0 or vanilla dimension saves.
- Do not claim compatibility with arbitrary terrain, lighting, optimization or rendering mods until tested.
- First runtime acceptance target is a dedicated test world in one DarkBlades dimension.
- Until a complete client/server vertical path exists, keep the native engine experimental; CubicChunks is not required or supported as a runtime dependency.

## Implementation stages

See PHASE-10-TALL-WORLD-ENGINE.md.


## Current implementation status — 2026-12-26

This status supersedes earlier statements in this document that no coremod bootstrap existed or that vanilla integration was still only proposed.

- SpongePowered Mixin 0.8.5 is bootstrapped by DarkBladesLoadingPlugin, configured through darkblades.mixins.json, and packaged with a generated refmap.
- The legacy custom ASM transformer has been removed. Active Mixins now cover World height/light queries, Chunk block/height/light access, ChunkCache reads, 24 entity-section allocation, server random ticks, client ViewFrustum allocation and RenderGlobal vertical bounds.
- Tall block writes create/remove TileEntities through the vanilla Chunk/World lifecycle as an initial bridge.
- TallChunkData remains the authoritative 24-section storage; vanilla Chunk's own section array and packet mask are not globally replaced.
- The custom tall chunk snapshot/delta network path remains separate from vanilla SPacketChunkData.
- No build, annotation processing, client launch, dedicated-server launch or GitHub Actions run has been performed for this Mixin migration. Runtime correctness remains unverified.


## Validation and follow-up corrections — 2026-12-26

- GitHub Actions run 604 (commit 0f1ad27) completed `gradle --no-daemon clean build` successfully, including the Gradle test task. This verifies compilation and the automated test suite at that commit; it does not verify Mixin application or gameplay in a live client/server.
- Follow-up source fixes expose tall-range TileEntity lookup and strong-power queries through TallBlockAccess, clamp the combined-light input, and treat Y=384 as open sky for neighbor-brightness queries in skylight dimensions.
- GitHub Actions runs 602–604 also passed after these source changes.
- Runtime correctness remains unverified until client and dedicated-server launches exercise all registered Mixins and tall chunk lifecycle paths.


## Loaded block validity bridge — 2026-12-26

`World.isValid(BlockPos)` is now dimension-gated for the three native tall dimensions. It accepts Y in `[0, 384)` only when the corresponding X/Z chunk is already loaded, using `ChunkProvider.getLoadedChunk` rather than a loading accessor. This closes a vanilla precondition that could otherwise reject positions above Y=255 before the patched Chunk facade is reached. Non-tall dimensions retain vanilla behavior. The exact Mixin target is configured with `require = 1`; runtime injection remains part of the deferred acceptance pass.
