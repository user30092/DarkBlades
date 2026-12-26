# Tall World vanilla access bridge

## Scope

This bridge is the first runtime integration layer for DarkBlades dimensions 71–73. It does not alter the Overworld or unrelated dimensions. The canonical storage remains the 24-section TallChunkData capability for Y=0..383.

## Bootstrap

DarkBladesLoadingPlugin is loaded through Forge 1.12.2's FMLCorePlugin manifest attribute. Its transformer is excluded from its own transformation package. FMLCorePluginContainsFMLMod is set because the same JAR contains the normal @Mod entry point.

The transformer resolves method names and descriptors through Forge's FMLDeobfuscatingRemapper, so it can identify MCP names while running with production SRG/obfuscated class files. It changes only World and Chunk.

## First bridged methods

- World.isOutsideBuildHeight(BlockPos): expands the allowed vertical range only for DarkBlades dimensions.
- World.getActualHeight(): reports 384 in those dimensions.
- World.isAreaLoaded(int,int,int,int,int,int,boolean): changes the vertical intersection limit from 256 to 384.
- World.checkLight and World.checkLightFor: enqueue the logical tall relight pipeline instead of using the fixed 16-section vanilla light engine.
- World.getLight, World.getLight(BlockPos, boolean), World.getLightFor, World.getCombinedLight and World.canSeeSky: query the logical tall light arrays.
- Chunk.getBlockState and Chunk.setBlockState: route Y=0..383 through the capability.
- Chunk.getHeightValue, Chunk.getLowestHeight and Chunk.getPrecipitationHeight: read the capability height map and compute precipitation against the actual tall block column.
- Chunk.getLightFor, Chunk.getLightSubtracted, Chunk.canSeeSky, Chunk.getTopFilledSegment and Chunk.isEmptyBetween: read logical tall light, section occupancy and the tall height map.
- Chunk constructor: expands its entity-section index from 16 to 24 and initializes the additional lists in registered tall dimensions, allowing entity storage/query loops to use the extra vertical range.
- WorldServer.updateBlocks random-tick iteration: supplies the capability's read-only 24-slot ExtendedBlockStorage array directly to the vanilla random-tick loop, avoiding per-tick allocations without changing Chunk.getBlockStorageArray globally.
- Chunk.checkLight, enqueueRelightChecks and recheckGaps: bypass the legacy 16-section relight bookkeeping; tall relight scheduling is owned by TallLightingEvents.
- ChunkCache block/light reads: allow all 24 sections to be compiled by the stock RenderChunk section compiler.
- ViewFrustum: allocates and indexes 24 vertical RenderChunk rows in tall dimensions.
- RenderGlobal.getRenderChunkOffset: uses the active world's vertical build height instead of a fixed 256 ceiling.

The normal World.setBlockState body remains in control. This preserves its vanilla flag processing, neighbor notifications, observers, comparator updates and world event listener notifications. The Chunk.setBlockState hook stores the state in the tall capability and sends a revisioned server-to-client delta. Each chunk has a monotonically increasing block revision persisted in NBT. The client rejects stale updates, applies only the next contiguous revision, and requests a full chunk snapshot when it detects a gap.

## Fail-closed behavior

- Missing tall capability in a registered tall dimension throws an explicit exception instead of silently falling through to a 16-section array.
- World.setBlockState rejects TileEntity placement in tall dimensions before reaching the 16-section vanilla TileEntity path. Direct low-level Chunk writes also reject them. A real tall TileEntity lifecycle is still required.
- Invalid Y values are left to vanilla build-height handling.
- Non-DarkBlades dimensions use untouched vanilla code.

## Known incomplete integration

This bridge is not a playable 384-high implementation by itself. Still required:

1. Runtime verification of the ViewFrustum / RenderGlobal / ChunkCache 24-section render path, including VBO and display-list chunk factories.
2. Correct chunk packet and section-mask replacement for initial tall chunk delivery; the existing custom NBT snapshot remains separate from vanilla chunk packets.
3. Entity collision enumeration and movement integration for tall blocks.
4. TileEntity lifecycle, ticking, lookup, save/load and packet synchronization.
5. Tall-aware precipitation, spawn selection, scheduled block ticks, structure bounds and every remaining fixed-height query.
6. Runtime verification in both integrated and dedicated-server sessions.
7. Verify random-tick distribution across all 24 sections and confirm vanilla relight bookkeeping is fully bypassed in tall dimensions.
7. Stress-test revision gaps, snapshot/delta ordering, and chunk-watch races under rapid block changes.

Do not remove the experimental status until those items pass the acceptance checklist.
