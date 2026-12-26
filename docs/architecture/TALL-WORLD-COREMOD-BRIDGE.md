# Tall World vanilla access bridge

## Scope and invariants

- Minecraft 1.12.2, Forge 14.23.5.2859, Java 8.
- DarkBlades dimensions 71–73 only.
- Valid block range: Y=0..383, 24 sections of 16 blocks.
- Vanilla dimensions retain vanilla height and storage semantics.
- Canonical tall block/light storage: the TallChunkData capability. Vanilla Chunk remains the X/Z owner and lifecycle host.

## Bootstrap

DarkBladesLoadingPlugin is loaded through the Forge FMLCorePlugin manifest entry. It bootstraps the embedded SpongePowered Mixin 0.8.5 runtime and registers darkblades.mixins.json. The plugin returns an empty ASM transformer list; the old TallWorldTransformer was deleted.

build.gradle declares Mixin for compile-time annotations, annotation processing and refmap generation, embeds the runtime into the mod JAR, and adds Mixin tweak metadata. The generated darkblades.refmap.json is included as a resource. GitHub Actions runs 602–604 completed `gradle --no-daemon clean build` successfully, including compilation and unit tests. Runtime Mixin application and client/server startup still require live validation.

## Active Mixin bridge

- world.TallWorldHeightMixin
  - World.isOutsideBuildHeight, getActualHeight, isAreaLoaded upper bound.
  - World light queries, sky visibility, combined light and tall light scheduling.
- chunk.TallChunkStorageMixin
  - Chunk block reads/writes, height-map queries, precipitation, section occupancy and light reads.
  - Expands the vanilla entity-section array from 16 to 24 for tall dimensions.
  - Replaces vanilla relight bookkeeping with TallLightingEvents scheduling.
- world.TallWorldServerTickMixin
  - Supplies the 24-section storage view to vanilla server random-tick iteration.
- world.TallChunkCacheMixin
  - Routes cached block and light reads to the tall-aware world facade.
- client.TallViewFrustumMixin
  - Changes the vertical RenderChunk count from 16 to 24 only in tall dimensions.
- client.TallRenderGlobalMixin
  - Uses the active dimension's vertical build height for render-chunk bounds.

All handlers delegate through TallWorldHooks; non-tall dimensions fall through to vanilla. Mixin injections use require = 1 so missing method targets fail loudly instead of silently disabling the bridge.

## Block and TileEntity flow

Normal World.setBlockState remains in control of flags and neighbor notifications. Its Chunk call is intercepted by TallChunkStorageMixin, which writes to TallChunkData, marks the chunk dirty, schedules tall lighting and sends the revisioned custom block delta.

For TileEntity-bearing states, the initial bridge removes/invalidate the old TileEntity and asks the new block for an instance through Block#createTileEntity(World, IBlockState). It then installs the instance through World#setTileEntity, reusing the vanilla Chunk position-keyed map and world tick lists. This is an initial implementation, not yet validated for high-Y save/load ordering, packet synchronization, unload/reload or all modded TileEntity providers.

## Still incomplete

1. Mixin annotation processing and refmap generation passed the automated ForgeGradle build; actual injection application at client/server startup remains unverified.
2. Entity spawn, AABB queries, tracking and movement across all vertical sections need runtime tests.
3. TileEntity NBT load ordering, ticking, packet synchronization, unload/reload and renderer behavior need runtime tests.
4. The custom light propagation pipeline needs correctness tests at section and chunk boundaries; vanilla relight queues are bypassed for tall dimensions.
5. The client renderer changes allocate 24 sections but have not been tested with actual mesh compilation, VBOs, culling, dimension transitions or graphics mods.
6. Vanilla chunk packet masks remain 16-section; the custom snapshot/delta protocol must be verified for initial delivery, resync, watch/unwatch and multiplayer ordering.
7. Spawn selection, scheduled ticks, precipitation, structures and other hard-coded height paths require a full audit.

Do not describe the 384-high world as playable until the acceptance checklist passes on both integrated and dedicated servers.


## Random-tick section view invariant

Vanilla WorldServer.updateBlocks compares every iterated entry against Chunk.NULL_BLOCK_STORAGE and then calls needsRandomTick(). A null entry would therefore cause a NullPointerException. TallChunkStorage now maintains a stable parallel 24-entry tick view in which every unallocated section is the vanilla sentinel and every allocated section points at its live ExtendedBlockStorage. The view is updated by section creation, replacement, clearing and explicit section installation, so the server loop performs no per-tick allocation. TallChunkStorageTickViewTest covers empty, allocated and cleared slots; it has not yet been executed.


## Revisioned TileEntity delta payload

TallBlockUpdateMessage now carries both the block-state NBT and the new TileEntity's full NBT payload. The server captures the TileEntity after installing it. The client applies the block state, performs the matching old/new TileEntity lifecycle transition, then reads the synchronized NBT into the resulting instance before notifying render listeners.

Same-block state changes preserve the existing TileEntity and call updateContainingBlockInfo rather than unnecessarily replacing it. Replacing/removing a TileEntity-bearing block removes the old instance before the new block state becomes visible, avoiding World.removeTileEntity consulting the new state.

Initial chunk delivery still depends on vanilla chunk TileEntity tags plus the custom TallChunkData snapshot; verify high-Y TileEntity tags in the actual 1.12.2 chunk packet and save/load path.


## Full-snapshot TileEntity ordering

TallChunkSyncMessage now carries a TallTileEntities list for all TileEntities in the chunk's 0..383 range. The client restores the 24-section TallChunkData payload first, clears stale high-Y entries from the vanilla chunk map and world tick lists, and then recreates TileEntities from their NBT tags against the restored block states. Incremental block deltas also carry the updated TileEntity NBT.

This is intended to recover high-Y TileEntities even if vanilla SPacketChunkData's 16-section mask cannot represent their sections. Pending TileEntity queues and packet ordering still require runtime verification.


## Loaded block validity bridge — 2026-12-26

`World.isValid(BlockPos)` is now dimension-gated for the three native tall dimensions. It accepts Y in `[0, 384)` only when the corresponding X/Z chunk is already loaded, using `ChunkProvider.getLoadedChunk` rather than a loading accessor. This closes a vanilla precondition that could otherwise reject positions above Y=255 before the patched Chunk facade is reached. Non-tall dimensions retain vanilla behavior. The exact Mixin target is configured with `require = 1`; runtime injection remains part of the deferred acceptance pass.
