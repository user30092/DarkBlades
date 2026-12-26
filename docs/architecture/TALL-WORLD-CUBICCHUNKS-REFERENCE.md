> **Source-state correction (2026-12-26):** The appended implementation-status notes below are historical and conflict with the current `main` source. The current tree registers `DarkMixinTransformer`, a custom LaunchWrapper ASM transformer; it does not contain the claimed active Sponge Mixin classes or `mixins.darkblades.json`. Use [TALL-WORLD-CUBICCHUNKS-AUDIT.md](TALL-WORLD-CUBICCHUNKS-AUDIT.md) as the current source-grounded audit. No CubicChunks runtime dependency or migration is intended.

# Tall World Engine — CubicChunks technical reference

Date: 2026-12-26

## Decision

DarkBlades keeps its own Tall World Engine. CubicChunks is an upstream technical reference and a source of selectively reusable implementation patterns or code, not a runtime dependency.

Target remains Minecraft 1.12.2 / Forge 14.23.5.2859, Y=0..383, 24 vertical sections of 16 blocks. Do not import CubicChunks' unbounded-height semantics, cube provider, world format, dimension registration or mandatory runtime mod.

Upstream repository: https://github.com/OpenCubicChunks/CubicChunks  
Reference branch: `MC_1.12`  
Reviewed commit: `f002581b58cbba7d27ad2d9f84e9bec6d353ceca`  
License: MIT for the main project. See upstream `license.txt` and `NOTICE.md`.

## What is worth reusing/adapting

1. **Mixin-based vanilla integration.** CubicChunks uses narrowly scoped mixins for World, Chunk, WorldServer, ChunkCache and client renderer paths. This is a much safer maintainability model than accumulating broad hand-written ASM instruction rewrites. DarkBlades should move its vanilla integration to Mixin injections with explicit descriptors, injection-count checks and fail-fast startup diagnostics.
2. **World height semantics.** Study `MixinWorld_HeightLimits` for dimension-aware build bounds, loaded-area semantics, light queries and entity update checks. Adapt the logic to the fixed 0..383 range and preserve vanilla behaviour outside registered DarkBlades dimensions.
3. **Chunk storage integration.** Study `MixinChunk_Cubes` for how the vanilla Chunk facade routes block access, height maps, tile entities, entities and light to vertical storage. Do not copy its cube/column abstraction wholesale: DarkBlades already has a fixed 24-section per-column storage model.
4. **TileEntity lifecycle.** Use CubicChunks' separation of per-vertical-container TileEntity maps and queued lifecycle work as a design reference. Implement a fixed-height equivalent with correct invalidation, world attachment, NBT, ticking and packet updates.
5. **Random ticking.** Study `MixinWorldServer_UpdateBlocks` and the upstream tick scheduling to ensure all 24 sections receive the intended vanilla random-tick rate without per-tick allocation or accidental changes to vanilla dimensions.
6. **Rendering.** Study `MixinViewFrustum_RenderHeightFix`, `MixinRenderGlobal`, and the RenderChunk mixins. Integrate 24 vertical render sections into the real client renderer; invalidating render ranges alone is not a renderer implementation.
7. **Lighting.** Study the upstream lighting manager and Phosphor-derived implementation. Adapt the propagation model to the fixed-height storage, chunk borders, skylight columns and the existing DarkBlades lighting queues. Do not simply disable vanilla relighting and mark chunks lit.
8. **Networking and persistence.** Study `PacketCubes`, `WorldEncoder`, cube watchers and storage code for ordering, tile entity tags, unload semantics and bounded packet formats. Keep DarkBlades' own protocol and NBT schema unless a migration is explicitly designed.

## Important architectural difference

CubicChunks is built around 16x16x16 cubes arranged vertically, with column objects and cube providers. DarkBlades currently uses one vanilla X/Z Chunk with 24 vertical ExtendedBlockStorage sections held by TallChunkData. The upstream algorithms are useful, but code that assumes cube coordinates, independent cube loading/unloading, cube watchers, cube tickets, per-cube biomes or infinite vertical ranges cannot be copied unchanged.

The first objective is not to imitate every CubicChunks subsystem. It is to make the existing fixed 24-section representation authoritative and correctly connected to vanilla gameplay, client rendering, lighting, entities, TileEntities, persistence and networking.

## Licensing and provenance

The upstream repository declares MIT. When source code or a substantial portion is copied or adapted, preserve the applicable upstream copyright and MIT permission/warranty notice in the copied source file or a clearly associated third-party notices file, and record the original path and the DarkBlades adaptation.

Upstream `NOTICE.md` identifies a separate Forge-derived async chunk I/O component under LGPL-2.1 and a Phosphor-derived lighting package with its own MIT copyright notices. Do not copy the Forge-derived async I/O code as part of this effort. If Phosphor-derived code is reused, retain its separate notices as well as the upstream MIT notice.

No CubicChunks source code is copied into DarkBlades by this reference document alone.

## Implementation sequence

- [ ] Replace the broad custom ASM transformer with a Mixin bootstrap/configuration and a small set of dimension-gated mixins.
- [ ] Make World and Chunk block access, build bounds, loaded checks and height queries consistently use TallChunkData.
- [ ] Complete TileEntity creation/removal/ticking/persistence/synchronization for Y=0..383.
- [ ] Integrate entity section indexing and entity tracking with the 24-section range.
- [ ] Complete client chunk/render section allocation, rebuild scheduling and frustum traversal.
- [ ] Replace the current incomplete lighting bypass with a complete tall-aware propagation lifecycle.
- [ ] Integrate server random ticks and scheduled block ticks across all 24 sections.
- [ ] Verify chunk persistence and the custom 24-section network protocol under join, watch, update, unload and resync.
- [ ] Add Mixin application tests for both client and dedicated-server targets, including injection-count assertions.
- [ ] Only after runtime acceptance tests, describe 384-high gameplay as playable.

## Primary upstream files reviewed

- `src/main/java/io/github/opencubicchunks/cubicchunks/core/asm/coremod/CubicChunksCoreMod.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinWorld_HeightLimits.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinChunk_Cubes.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/asm/mixin/selectable/common/MixinWorldServer_UpdateBlocks.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinViewFrustum_RenderHeightFix.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinRenderGlobal.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/lighting/LightingManager.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/network/PacketCubes.java`
- `src/main/java/io/github/opencubicchunks/cubicchunks/core/world/cube/Cube.java`

## Validation status

This is a source review and architecture decision only. No Gradle build, client launch, dedicated-server launch or GitHub Actions run was performed as part of this review.


## First Mixin migration landed

DarkBlades now embeds SpongePowered Mixin 0.8.5, bootstraps it from the Forge coremod, packages a generated refmap, and registers `darkblades.mixins.json`. The first migrated hook is `World.isOutsideBuildHeight(BlockPos)`:

- `TallWorldHeightMixin` injects at method HEAD with `require = 1`.
- Only registered DarkBlades tall dimensions override the result, using the fixed 0..383 bounds.
- All other dimensions continue through the untouched vanilla method.
- The previous ASM `World` transformation has been removed; the remaining transformer still handles Chunk, ChunkCache, ViewFrustum, RenderGlobal and WorldServer pending their individual migrations.

This is deliberately a narrow migration, not a claim that the entire coremod has been replaced. The Mixin bootstrap, refmap generation and remapping pass the automated ForgeGradle build. Runtime injection still requires a Forge 14.23.5.2859 client and dedicated-server launch before being considered validated.


## Second migration pass: World and Chunk facades

The Mixin bridge now owns the principal fixed-height facade methods:

- `World`: build-height checks, actual height, area-loaded upper bound, light queries, sky visibility, combined light, light scheduling, and rejection of unsupported TileEntity placement.
- `Chunk`: block reads/writes, height-map reads, precipitation height, top-filled/empty-range checks, and block/sky light reads.
- The previous direct ASM implementations of those World and Chunk facade methods were removed to avoid double interception.
- The remaining ASM bridge is now limited to Chunk constructor entity-section expansion, vanilla relight-loop guards/population handling, WorldServer random-tick storage, and the renderer-specific hooks.

The Mixin injections are dimension-gated through `TallWorldHooks`; ordinary dimensions fall through to vanilla. This still does not complete TileEntity lifecycle, entity AABB/tracking, full lighting propagation correctness or real client rendering validation.


## TileEntity lifecycle bridge — initial implementation

Tall block writes no longer reject every TileEntity block. When a tall block changes, the Chunk hook now:
- invalidates/removes an existing TileEntity when the old state owns one;
- asks the new block for its TileEntity via `Block#createTileEntity(World, IBlockState)`;
- installs a non-null result through `World#setTileEntity`, allowing vanilla Chunk's position-keyed map and world tick lists to own it;
- marks the chunk dirty so vanilla chunk serialization persists its TileEntity map alongside the TallChunkData capability.

This reuses vanilla's 1.12.2 TileEntity storage and lifecycle instead of inventing a second map. It remains an initial bridge: high-Y NBT load ordering, chunk unload/reload, client update packets, ticking and renderer behaviour must be verified before calling TileEntity support complete.


## Third migration pass: Chunk lifecycle and server ticking

The Mixin migration now also owns:
- Chunk construction: expands the vanilla entity-section index from 16 to 24 for registered tall dimensions.
- Chunk relight lifecycle: suppresses vanilla 0..255 relight paths and queues the TallLightingEvents pipeline instead.
- Chunk light-population hook: marks the tall chunk's logical light population and schedules the tall relight pipeline.
- WorldServer random ticking: redirects the vanilla section-array lookup to TallChunkData's 24-section iteration view.

The legacy ASM transformer no longer targets World, Chunk or WorldServer. It currently remains only for ChunkCache and client renderer integration (ViewFrustum and RenderGlobal). This reduces overlap and leaves the remaining client-side bytecode work isolated.


## Current bridge status — 2026-12-26 (supersedes earlier ASM transition notes)

All vanilla integration hooks have now been moved to Sponge Mixin. The old `TallWorldTransformer` source file has been deleted, and the loading plugin returns an empty ASM transformer list.

Active Mixin classes:
- `world.TallWorldHeightMixin`: World build bounds, actual height, area-loaded upper bound, light queries and tall light scheduling.
- `chunk.TallChunkStorageMixin`: Chunk block/height/light facade, 24 entity-section allocation, vanilla relight bypass and TileEntity create/remove bridge.
- `world.TallWorldServerTickMixin`: server random-tick iteration over all 24 sections.
- `world.TallChunkCacheMixin`: cached block and light access.
- `client.TallViewFrustumMixin`: 24 vertical render sections.
- `client.TallRenderGlobalMixin`: dynamic tall render bounds.

The project embeds Mixin 0.8.5, bootstraps it from the Forge coremod, and configures annotation processing/refmap packaging. This is a source-level migration only. The Mixin annotation processor, generated refmap, actual injection application, shaded runtime, dedicated server and client remain unverified until a local Forge 14.23.5.2859 build and launch are performed.


## TileEntity delta synchronization

The custom revisioned tall block update now transports TileEntity NBT alongside block-state NBT. The client performs matching TileEntity creation/removal, preserves an existing instance for same-block property changes, and applies the received NBT before render notification. Initial chunk delivery, packet size limits, high-Y chunk-load NBT ordering and dedicated-server/client ticking still need runtime verification.
