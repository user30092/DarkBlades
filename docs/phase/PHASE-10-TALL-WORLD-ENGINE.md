# Phase 10 — DarkBlades Tall World Engine

Status: capability persistence, initial tall terrain generation, custom snapshot/delta transport and first logical light propagation are implemented. The native DarkMixin source integration covers the six vanilla World/Chunk/tick/cache/render groups; actual runtime verification and complete Tall World gameplay remain outstanding.

## Target contract

- Minecraft 1.12.2 / Forge 14.23.5.x runtime target / Java 8 / Gradle 5.6.4 (14.23.5.2859 automated build baseline).
- DarkBlades dimensions 71, 72 and 73: Y=0..383; 24 sections.
- Overworld and unrelated dimensions remain vanilla-height.
- CubicChunks is not a dependency; all tall-world development targets the native engine. The engine remains experimental until acceptance gates pass.

## Subphases and exit gates

### 10.1 — Research and architecture
- [x] Inspect repository build, entry point, dimension registration, provider, generator, metadata and current CubicChunks integration.
- [x] Verify key 1.12.2 Chunk, ExtendedBlockStorage, World, WorldProvider, ViewFrustum and Forge chunk-data/coremod API surfaces against 1.12.2 documentation.
- [x] Record architecture, storage, network, rendering and lighting contracts.
- [ ] Inspect exact Forge 14.23.5.2859 runtime bytecode and verify all transformer target matches before enabling a release build.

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
- [x] Add an experimental coremod bootstrap and dimension-scoped World/Chunk hooks for block access, height bounds, height maps and logical light queries; runtime verification remains pending.
- [x] Add an early World.setBlockState guard that rejects TileEntity placement in tall dimensions rather than entering vanilla's fixed-size TileEntity path.
- [x] Expand Chunk entity-list storage to 24 vertical slices for tall dimensions; runtime entity tracking still needs validation.
- [ ] Integrate full TileEntity/biome lifecycle and validate every transformed method against the exact 14.23.5.2859 runtime.
- [x] Add deterministic 384-high base terrain generation into the native section layer.
- [ ] Replace vanilla ChunkProvider/ChunkPrimer assumptions with tall-aware provider and primer.
- [ ] Preserve all vanilla dimension behavior.

### 10.4 — Persistence
- [ ] Finalize versioned codec, checksums, bounded decode and atomic replacement.
- [ ] Integrate save/load without mutating Overworld NBT.
- [ ] Test restart and corrupted/unknown versions.

### 10.5 — World API and gameplay
- [x] Redirect Chunk height, lowest-horizon and precipitation-height queries to the 384-block column data.
- [ ] Audit remaining World/WorldServer bounds, spawn, scheduled ticks and dimension travel.
- [ ] Update DarkBlades generators to generate throughout the vertical volume where designed.

### 10.6 — Lighting
- [x] Add full logical-chunk skylight and block-light rebuilds across all 24 sections, with opacity-aware direct sky, emission seeding and breadth-first propagation.
- [x] Add deferred relight scheduling on chunk load, terrain generation, chunk snapshot receipt and high-Y block mutation; import light from already-loaded horizontal neighbors without force-loading.
- [x] Make full-chunk relighting resumable across ticks with a 4096-operation per-world-tick budget and cancellation on chunk/world unload.
- [x] Reconcile changed horizontal light borders by scheduling only affected loaded neighbors.
- [ ] Replace clear-and-rebuild with incremental light removal/reseed so old light is not temporarily cleared while a job runs.
- [x] Expose explicit tall-aware SKY/BLOCK and packed combined-light query methods through TallWorldAccess/TallBlockAccess.
- [x] Add experimental hooks for vanilla World/Chunk light queries and relight scheduling; runtime validation remains pending.
- [ ] Integrate logical light with the client renderer and validate lighting convergence.
- [ ] Validate vertical and cross-chunk boundaries, source removal, save/reload during active jobs and load-order convergence.

### 10.7 — Network
- [x] Add full tall-chunk snapshot on ChunkWatchEvent and server-authoritative block-state delta packets.
- [ ] Implement protocol handshake, section/light/TileEntity deltas and revision ordering.
- [ ] Validate malformed packet rejection and server authority.

### 10.8 — Client rendering
- [x] Add an experimental 24-section ViewFrustum index for registered tall dimensions and dynamic RenderGlobal vertical culling.
- [x] Route ChunkCache block/light reads through tall World/Chunk APIs so vanilla RenderChunk section compilation can inspect Y=0..383.
- [ ] Validate both chunk render factories, vertical culling, chunk-cache bounds and TileEntity bounds at runtime.
- [ ] Verify vertical movement, culling and performance.

### 10.9 — Realm rollout
- [ ] Enable one test dimension first, then all three.
- [ ] Test portal travel, save/reload and mixed vanilla/tall dimension sessions.

### 10.10 — CubicChunks retirement (metadata removal authorized by user)
- [x] Remove required-after metadata and mcmod.info dependency.
- [x] Update README and legacy integration documentation to native-engine-only direction.
- [ ] Verify no CubicChunks API imports or runtime references remain.
- [ ] Complete native engine integration and runtime acceptance; metadata removal does not imply a playable 384-high world.

## Current repository facts

DarkDimensions registers IDs 71–73. DarkDimensionProvider still extends WorldProviderSurface. DarkRealmWorldGenerator is a legacy IWorldGenerator and uses World.getHeight to find a surface; it is not a volume generator. CubicChunks is no longer declared in @Mod or mcmod.info; build.gradle has no CubicChunks dependency declaration.

## Validation policy

The user has authorized removal of CubicChunks and selected the native engine as the sole target. Do not describe the project as supporting playable 384-block worlds until the end-to-end gates above pass.


### 10.6 — first logical light propagation package (2026-12-26)
- Added TallLightingEngine with independent skylight and block-light rebuild passes for all 24 logical sections.
- Direct skylight is computed per column from the top of the 384-block volume and attenuated by each block's opacity; opaque cells stop direct sky.
- Block light is seeded from block emission. Separate breadth-first queues propagate both channels through section boundaries with target-opacity attenuation.
- Already-loaded horizontal neighboring chunks contribute boundary light; unloaded chunks are never requested by the relight pass.
- Added TallLightingEvents: chunk loads enqueue the chunk and loaded neighbors; at most one chunk rebuild is processed per world tick. Generation, tall block mutations and client snapshot/delta application also enqueue relighting.
- This is not yet a fine-grained incremental solver. One chunk rebuild can still be expensive, and cross-chunk convergence under arbitrary load orders is not guaranteed. Vanilla light queries and rendering still use vanilla paths.
- No build, tests or GitHub Actions were run, per the current coding instruction.


### 10.6 — budgeted lighting and border convergence (2026-12-26)
- Reworked TallLightingEngine into resumable RelightJob stages: clear, direct skylight, emission seeding, horizontal boundary import, skylight flood and block-light flood.
- TallLightingEvents advances no more than 4096 voxel/queue operations per world END tick. Jobs retain their cursors and flood queues between ticks.
- Full-opacity blocks now stop indirect propagation rather than allowing attenuated light to leak through opaque blocks.
- The job fingerprints each horizontal border before rebuilding and schedules only neighbors whose final edge light changed. This provides iterative convergence through loaded chunks without unconditional ping-pong.
- Active jobs are cancelled if their chunk unloads; all scheduler state is cleared when the world unloads.
- Remaining: incremental light removal/reseed without clearing the whole chunk, persisted jobs, wall-clock adaptive budgets, vanilla light query and renderer integration, and runtime validation.


### 10.6 — tall-aware light query surface (2026-12-26)
- Added explicit channel queries for SKY and BLOCK light and a packed combined-light method matching IBlockAccess bit layout.
- TallBlockAccess exposes separate channel reads for future custom renderers.
- This remains an opt-in API. Vanilla World.getLightFor and the stock renderer are not redirected.


### 10.3/10.6 — experimental vanilla access bridge (2026-12-26)
- Added IFMLLoadingPlugin bootstrap, JAR manifest coremod attributes and ForgeGradle development-run loading properties.
- Added a remapper-aware transformer for World and Chunk method signatures. It routes block reads/writes, height-map reads and light queries into the existing 24-section capability for dimensions 71–73 only.
- World.setBlockState remains the vanilla method, preserving its flags, neighbor notifications, observers and comparator behavior; Chunk.setBlockState is the storage interception point.
- Expanded the World build-height predicate and area-loaded vertical range to 384, and exposed 384 through the custom WorldProvider.
- Routed vanilla light checks into the resumable tall relight scheduler rather than the fixed-height vanilla solver.
- Added boundary/section-layout tests. They have not been executed.
- Important: this is an experimental first bridge, not yet validated against a running 14.23.5.2859 client/server. The transformer must be verified by build and launch before considering it safe. The renderer, TileEntity lifecycle, complete packet path, entity collision and remaining fixed-height methods are still incomplete.


### 10.7 — resynchronization request hardening (2026-12-26)
- Server resync requests now reject dead players, negative client revisions, wrong-dimension requests and out-of-range chunk coordinates before scheduling a snapshot response.
- Requests are accepted only for already-loaded chunks within the existing 256-block player radius; the handler never generates a chunk to answer a resync.
- Added a five-world-tick per-player cooldown to prevent repeated revision gaps or malformed clients from causing an unbounded stream of full 24-section snapshots.
- Added stale limiter-entry cleanup and a null guard for chunks that become unavailable before response construction.
- Remaining: protocol version/feature handshake, bounded/compressed snapshot framing, explicit section/light/TileEntity delta ordering, and malformed-payload/runtime tests.

### 10.8 — experimental stock section-renderer bridge (2026-12-26)
- ViewFrustum.setCountChunksXYZ now has a dimension-scoped override that allocates 24 vertical RenderChunk rows for DarkBlades dimensions while leaving other dimensions at vanilla values.
- RenderGlobal's vertical render-chunk adjacency bound is changed to use the active world's actual build height.
- ChunkCache block and light access paths are redirected to World/Chunk tall-aware hooks, and their fixed 256 bound is replaced by a dimension-scoped build-height query.
- Chunk.isEmptyBetween is redirected to the tall capability so the stock section compiler does not incorrectly skip sections above Y=255.
- This is an experimental patch based on the 1.12.2 stable_39 source/API surface. It has not been compiled or run. Exact Forge 14.23.5.2859 method matching, GL lifecycle, visibility traversal, and performance remain unverified.


### 10.5 — tall height and precipitation queries (2026-12-26)
- Chunk.getLowestHeight now reads the minimum of the tall column height map.
- Chunk.getPrecipitationHeight now scans the authoritative tall block column for the highest movement-blocking or liquid material, avoiding the stale vanilla 0..255 precipitation cache.
- These query hooks are experimental and await runtime tests with rain, snow, spawn selection and structure generation.


### 10.9 — revisioned tall block synchronization (2026-12-26)
- Added a persistent per-chunk block revision to capability NBT.
- Server block deltas carry the resulting revision; the client applies only the exact next revision and ignores stale packets.
- Added a client-to-server resync request. The server validates dimension, world bounds and player proximity before returning a full chunk snapshot.
- Snapshot application refuses to overwrite a client chunk with a newer revision.
- Added unit tests for mutation revisions, gap rejection and NBT round-trip persistence. Tests have not been executed.


### 10.10 — tall entity slices and safe TileEntity rejection (2026-12-26)
- Tall-dimension Chunk constructors now expand the entityLists array from 16 to 24 and initialize the eight new ClassInheritanceMultiMap buckets. Existing add/remove/query loops already clamp and iterate using the array length, so they now cover Y=256..383.
- World.setBlockState now rejects TileEntity-bearing block states in the tall range before the vanilla chunk TileEntity path can access fixed 16-section storage.
- The low-level Chunk hook still fails explicitly for unsupported direct TileEntity writes. Full TileEntity storage, ticking, lookup and synchronization remain unfinished.
- No build or runtime tests have been executed.


### 10.11 — tall random ticks and legacy relight isolation (2026-12-26)
- WorldServer.updateBlocks now supplies a shallow copy of the tall capability's 24 ExtendedBlockStorage references to the vanilla random-tick iteration. The global Chunk.getBlockStorageArray API remains unchanged for vanilla serialization and packet code.
- Chunk.checkLight marks terrain/light population complete and queues the tall relight pipeline. Chunk.enqueueRelightChecks and Chunk.recheckGaps are bypassed for tall dimensions to avoid the old 16-section light bookkeeping.
- This remains experimental pending dedicated-server runtime tests and verification that all random-ticking blocks receive expected tick frequency.


### 10.12 — upstream technical reference review (2026-12-26)
- Reviewed OpenCubicChunks/CubicChunks branch `MC_1.12` at `f002581b58cbba7d27ad2d9f84e9bec6d353ceca`.
- Recorded a selective reuse strategy in `docs/architecture/TALL-WORLD-CUBICCHUNKS-REFERENCE.md`.
- Decision: keep DarkBlades' fixed 24-section TallChunkData representation and custom protocol; use upstream Mixin integration, TileEntity lifecycle, lighting, rendering, tick and persistence implementations as technical references. No CubicChunks runtime dependency and no unbounded cube/column architecture.
- MIT provenance requirements and the separately licensed Forge-derived async I/O component are documented. No upstream source has been copied yet.
- Next implementation priority: replace the current broad ASM rewrite approach with dimension-gated Mixin integrations and strict client/server injection tests. Build/runtime validation remains pending; GitHub Actions were not run.


### 10.13 — first Mixin migration
- Added embedded SpongePowered Mixin 0.8.5 runtime, coremod bootstrap, manifest tweak metadata, annotation processing and generated refmap packaging.
- Added `darkblades.mixins.json` and `TallWorldHeightMixin`, a dimension-gated injection for `World.isOutsideBuildHeight(BlockPos)`.
- Removed the old ASM `World` patch path to prevent two transformers owning the same method. The ASM transformer remains for the not-yet-migrated Chunk and renderer integrations.
- Narrowed transformer exclusions so Mixin classes and `TallWorldHooks` remain eligible for Forge runtime remapping.
- Existing `TallWorldBoundsTest` covers Y=-1, 0, 255, 256, 383 and 384. It has not been run in this pass.
- Build, Mixin AP/refmap generation, client/server launch and injection verification remain untested. Do not enable a release build until those gates pass.


### 10.14 — World and Chunk facade migration
- Expanded `TallWorldHeightMixin` to cover World build bounds, actual height, area-loaded upper bound, light and sky queries, light scheduling, and TileEntity placement rejection.
- Added `TallChunkStorageMixin` for block reads/writes, height map and precipitation queries, section emptiness, top-filled segment and block/sky light reads.
- Removed the corresponding direct ASM hooks. Existing ASM remains only for Chunk entity section array expansion, vanilla relight guards, WorldServer random-tick storage and renderer indexing.
- The facade now has a coherent path for normal World block access to reach TallChunkData in registered tall dimensions; this is source-level integration only until runtime validation.
- Existing bounds tests remain in place. No Gradle build, Mixin AP/refmap verification, client/server launch or GitHub Actions run was performed.


### 10.15 — initial TileEntity lifecycle bridge
- Tall block placement no longer rejects all TileEntity-bearing states.
- Tall block replacement removes/invalidate the previous TileEntity, creates the new one through `Block#createTileEntity`, and installs it through `World#setTileEntity`.
- Chunk dirty state is set so the vanilla TileEntity position map is included in chunk saves; existing vanilla tick lists and chunk load/unload paths are reused.
- This is not yet a completed TileEntity milestone: verify NBT ordering at high Y, server/client synchronization, unload/reload, invalidation and ticking in a live Forge runtime.


### 10.16 — Chunk lifecycle and server tick migration
- Moved 24-entry Chunk entity-section expansion into `TallChunkStorageMixin`.
- Moved Chunk vanilla relight suppression and tall light-population scheduling into Mixin injections.
- Added `TallWorldServerTickMixin` to route vanilla random block ticking through the 24-section TallChunkData view.
- Removed Chunk and WorldServer from the legacy ASM transformer. The transformer now targets only ChunkCache, ViewFrustum and RenderGlobal.
- No build or runtime tests have been run; constructor shadowing, redirect matching and random-tick behaviour remain acceptance-test items.


### 10.17 — retire the ASM transformer
- Added `TallChunkCacheMixin` for cached block and light reads.
- Added client Mixins for ViewFrustum's 24-section allocation and RenderGlobal's tall vertical render bounds.
- Removed the last ViewFrustum/RenderGlobal ASM patches.
- Removed `TallWorldTransformer.java`; `DarkBladesLoadingPlugin#getASMTransformerClass` now returns an empty array. All current vanilla hooks are registered through `darkblades.mixins.json`.
- Active Mixin classes are listed in `docs/architecture/TALL-WORLD-CUBICCHUNKS-REFERENCE.md`.
- Mixin runtime packaging and annotation-processor/refmap generation remain unverified. No Gradle build, client/server launch or GitHub Actions run was performed.


### 10.18 — random-tick section contract correction
- Audited the 1.12.2 source and confirmed Chunk.NULL_BLOCK_STORAGE is null; vanilla WorldServer.updateBlocks skips null section entries.
- Removed the unnecessary duplicate tick array. TallChunkStorage now exposes its stable 24-slot backing array directly, with null for unallocated sections and actual ExtendedBlockStorage instances for allocated sections.
- Added TallChunkStorageTickViewTest for empty, allocated and cleared slots.
- Tests remain unexecuted pending the agreed consolidated validation pass.


### 10.19 — tall access consistency and automated validation (2026-12-26)
- Corrected `TallBlockAccess.getTileEntity`: high-Y TileEntity lookup now delegates to the owning World/Chunk lifecycle instead of unconditionally returning null above Y=255.
- Corrected `TallBlockAccess.getStrongPower`: tall positions now query the World rather than silently reporting zero redstone power.
- Clamped the minimum block-light argument in the adapter's combined-light query to the valid 0..15 range.
- Corrected World neighbor-brightness queries at the top boundary: the virtual position immediately above Y=383 is treated as open sky in dimensions with skylight, while dimensions without skylight return zero.
- Updated storage and rendering architecture documentation to reflect the actual Mixin facade, entity-section expansion, TileEntity bridge and remaining runtime gaps.
- GitHub Actions runs 602, 603 and 604 completed `gradle --no-daemon clean build` successfully after the source fixes. The Gradle build includes the unit-test task. This is automated compile/unit-test evidence, not live Forge client/server validation.
- Remaining acceptance work: verify Mixin application, high-Y TileEntity save/load/ticking, full renderer traversal, entity persistence, vanilla packet interactions and legacy generator behavior in a running client and dedicated server.


### 10.20 — prediction-safe client synchronization (2026-12-26)
- Separated local client-predicted block mutations from authoritative chunk revision updates. Predicted writes update the local section and height cache but do not consume server revisions or mark persistent chunk data dirty.
- Authoritative block deltas now consume the next revision even when their block state already matches a client prediction.
- Client delta handling applies authoritative TileEntity NBT even when the block state itself did not change, and creates a missing TileEntity when the authoritative state requires one.
- Removed the redundant second server chunk dirty notification; the capability dirty listener already marks the owning chunk.
- Added unit coverage for matching and conflicting client predictions at Y=300 and for the authoritative revision sequence.
- Automated checks have intentionally not been run during this coding batch; validate the full phase together as requested.


### 10.21 — stale snapshot safety (2026-12-26)
- Client full-chunk snapshot handling now validates chunk coordinates and checks that the target chunk is already loaded before accessing it.
- Delayed snapshots no longer force-load chunks after a client unload, view-distance change or dimension transition.
- Automated validation remains deferred until the current implementation batch is complete.


### 10.22 — entity section constructor coverage (2026-12-26)
- Expanded the Chunk entity-section array for both the (World, x, z) and (World, x, z, ChunkPrimer) constructors.
- This covers generated and loaded chunks that bypass the convenience constructor; the shared helper is idempotent if the overloads delegate.
- Entity tracking still requires live client/server validation.


### 10.23 — TileEntity snapshot validation (2026-12-26)
- Client snapshot application now requires the TileEntity list before replacing chunk data and bounds the number of entries processed.
- TileEntity entries are checked for integer coordinates, chunk ownership, valid Y range and duplicate positions before creation.
- This protects the existing client TileEntity set from incomplete/malformed snapshots. Runtime lifecycle validation remains pending.


## Tall section-array bridge — 2026-12-26

A proposed global interception of `Chunk.getBlockStorageArray()` was withdrawn after reviewing the vanilla Anvil save/load path: that accessor may be used by the legacy serializer, so returning 24 entries there could create incompatible `Sections` NBT and break reloads. The accessor remains vanilla. The 24-slot capability array is exposed only through explicit tall-aware hooks, including the dedicated server random-tick redirect. Rendering must consume tall block/light data through the patched `ChunkCache`/`TallBlockAccess` path rather than relying on a global section-array replacement.

This is a safer source-level boundary, not proof of renderer correctness. Renderer, lighting, third-party mod iteration, and save/reload behavior still require the deferred consolidated runtime validation pass.


## Loaded block validity bridge — 2026-12-26

`World.isValid(BlockPos)` is now dimension-gated for the three native tall dimensions. It accepts Y in `[0, 384)` only when the corresponding X/Z chunk is already loaded, using `ChunkProvider.getLoadedChunk` rather than a loading accessor. This closes a vanilla precondition that could otherwise reject positions above Y=255 before the patched Chunk facade is reached. Non-tall dimensions retain vanilla behavior. The exact Mixin target is configured with `require = 1`; runtime injection remains part of the deferred acceptance pass.

## 10.18 — native DarkMixin replacement

- [x] Replace the mixed Sponge Mixin/custom bootstrap with one LaunchWrapper transformer registry.
- [x] Add MCP/SRG/Notch-aware selectors for methods and fields with exact descriptor and match-count validation.
- [x] Migrate World validity, build-height, lighting, actual-height and area-loaded hooks.
- [x] Migrate Chunk entity-section allocation, relight, block access, height, precipitation and light hooks.
- [x] Migrate ChunkCache block/light reads and WorldServer random-tick storage redirection.
- [x] Migrate ViewFrustum section allocation and RenderGlobal vertical-bound constants.
- [x] Remove Sponge Mixin source handlers, configuration, runtime shading, annotation processing and manifest registration.
- [ ] Verify all transformed bytecode with a JVM verifier on development and reobfuscated production class forms.
- [ ] Launch the dedicated server and client on multiple Forge 14.23.5 builds.
- [ ] Test entity indexing, random ticks, block updates, lighting, rendering, TileEntities and save/reload in tall realms.

DarkMixin is a deliberately constrained framework for the exact operations
DarkBlades uses; it is not an attempt to reproduce the complete Sponge Mixin
API. Any target drift that removes or duplicates a required site is a
transformation failure. The former mixed bootstrap and archive-filtering
approach is retired.


## Forge 1.12.2 compatibility validation matrix

The GitHub Actions build now compiles the complete mod and runs the test suite
against three representative Forge 1.12.2 patch builds:

| Forge build | Matrix role |
| --- | --- |
| 14.23.5.2768 | Early 14.23.5 baseline |
| 14.23.5.2847 | Later 14.23.5 baseline |
| 14.23.5.2859 | Final/current development baseline |

Each matrix leg must independently pass dependency resolution, compilation,
unit tests, JAR validation and artifact packaging. The workflow downloads the
source by immutable commit SHA so branch names and pull-request merge refs do
not affect source retrieval.

This matrix establishes build-time compatibility only for the listed
versions. It does not prove that every Forge 1.12.2 build is compatible, nor
does it replace launch tests. The next acceptance stage must start a dedicated
server and a client on each matrix build, then exercise the three tall
dimensions, class transformation, chunk lifecycle, lighting, rendering,
TileEntity persistence and save/reload. Do not mark the engine release-ready
until those runtime gates pass.


## Compatibility matrix — verified CI results (2026-12-26)

| Forge build | ForgeGradle artifact resolution | Project build/tests | Status |
| --- | --- | --- | --- |
| 14.23.5.2768 | Failed: legacy UserDev 2 artifact vs FG3 UserDev 3 request | Not reached | Not verified |
| 14.23.5.2847 | Failed: legacy UserDev 2 artifact vs FG3 UserDev 3 request | Not reached | Not verified |
| 14.23.5.2859 | Passed | Passed | Build/test verified; runtime still unverified |

The failure on 2768/2847 is a build-toolchain artifact-format mismatch, not evidence
of a DarkMixin bytecode incompatibility. Forge 1.12.2 releases in this range do not
all use the same UserDev package generation. Supporting these versions requires a
proper legacy ForgeGradle 2.3 build path (or another verified way to consume the
UserDev 2 package), not a repository URL workaround or a suppressed CI failure.
Until that toolchain path exists and runs the full project tests, these releases
must remain marked unverified.
