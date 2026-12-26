package com.darkworld.coremod;

import com.darkworld.network.NetworkHandler;
import com.darkworld.world.tall.TallChunkCapability;
import com.darkworld.world.tall.TallChunkData;
import com.darkworld.world.tall.TallLightingEvents;
import com.darkworld.world.tall.TallWorldConstants;
import com.darkworld.world.tall.TallWorldRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Runtime bridge invoked by the coremod transformer. */
public final class TallWorldHooks {
    private static final Logger LOGGER = LogManager.getLogger("DarkBladesTallWorld");
    private static final AtomicBoolean[] HEIGHT_TRACE = traceFlags();
    private static final AtomicBoolean[] WORLD_WRITE_TRACE = traceFlags();
    private static final AtomicBoolean[] VALID_TRACE = traceFlags();
    private static final AtomicBoolean[] WRITE_TRACE = traceFlags();

    private TallWorldHooks() { }

    private static AtomicBoolean[] traceFlags() {
        return new AtomicBoolean[] { new AtomicBoolean(), new AtomicBoolean() };
    }

    /**
     * Emits one diagnostic per hook and logical side when a tall-dimension
     * path reaches Y >= 256. This distinguishes World validation from the
     * actual Chunk storage write without producing per-block log spam.
     */
    private static void traceHighY(String hook, World world, BlockPos pos,
                                   String detail, AtomicBoolean[] flags) {
        if (world == null || pos == null || pos.getY() < 256 || !isTall(world)) return;
        int side = world.isRemote ? 0 : 1;
        if (flags[side].compareAndSet(false, true)) {
            LOGGER.info("[TallWorldTrace] hook={} side={} dimension={} pos={} {}",
                hook, side == 0 ? "client" : "server",
                world.provider.getDimension(), pos, detail);
        }
    }

    /** Logs the actual World.setBlockState entry, avoiding height-query traces consumed by reads. */
    public static void traceWorldSetBlockState(World world, BlockPos pos,
                                               IBlockState state, int flags) {
        traceHighY("World.setBlockState", world, pos,
            "state=" + state + " flags=" + flags, WORLD_WRITE_TRACE);
    }

    public static boolean isTall(World world) {
        return world != null && world.provider != null
            && TallWorldRegistry.isTallDimension(world.provider.getDimension());
    }

    public static boolean skipVanillaRelightChecks(Chunk chunk) {
        return chunk != null && chunk.getWorld() != null && isTall(chunk.getWorld());
    }

    public static boolean handleTallChunkLightPopulation(Chunk chunk) {
        if (!skipVanillaRelightChecks(chunk)) return false;
        chunk.setTerrainPopulated(true);
        chunk.setLightPopulated(true);
        TallLightingEvents.scheduleWithNeighbors(chunk.getWorld(), chunk.x, chunk.z);
        return true;
    }

    public static net.minecraft.world.chunk.storage.ExtendedBlockStorage[] getTickStorageArray(Chunk chunk) {
        if (chunk == null || chunk.getWorld() == null || !isTall(chunk.getWorld())) {
            return chunk == null ? new net.minecraft.world.chunk.storage.ExtendedBlockStorage[0]
                : chunk.getBlockStorageArray();
        }
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        return data.getStorage().getSectionsForIteration();
    }

    public static int getEntitySectionCount(World world) {
        return isTall(world) ? TallWorldConstants.SECTION_COUNT : -1;
    }

    /**
     * World.isValid is used by vanilla block and loaded-state queries before
     * they reach Chunk. Keep its loaded-only semantics while extending the
     * vertical range; never ask the provider to synchronously generate a chunk.
     * Returns -1 for non-tall worlds, otherwise 1/0 for valid/invalid.
     */
    public static int isValidBlockPosition(World world, BlockPos pos) {
        if (!isTall(world)) return -1;
        if (pos == null) return 0;
        if (isOutsideBuildHeight(pos.getY())) {
            traceHighY("World.isValid", world, pos, "result=outside", VALID_TRACE);
            return 0;
        }
        // Preserve vanilla's horizontal chunk-loaded semantics. DarkBlades
        // stores all 24 vertical sections in one X/Z Chunk capability.
        boolean loaded = world.isBlockLoaded(pos);
        traceHighY("World.isValid", world, pos, "result=" + (loaded ? "loaded" : "unloaded"), VALID_TRACE);
        return loaded ? 1 : 0;
    }

    public static int isOutsideBuildHeight(World world, BlockPos pos) {
        if (!isTall(world) || pos == null) return -1;
        boolean outside = isOutsideBuildHeight(pos.getY());
        traceHighY("World.isOutsideBuildHeight", world, pos,
            "result=" + (outside ? "outside" : "inside"), HEIGHT_TRACE);
        return outside ? 1 : 0;
    }
    public static boolean isOutsideBuildHeight(int y) {
        return y < TallWorldConstants.MIN_Y || y >= TallWorldConstants.MAX_Y_EXCLUSIVE;
    }

    public static IBlockState getBlockState(Chunk chunk, BlockPos pos) {
        TallChunkData data = getData(chunk, pos);
        return data == null ? null : data.getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    public static IBlockState setBlockState(Chunk chunk, BlockPos pos, IBlockState state) {
        if (chunk != null && chunk.getWorld() != null && pos != null
            && isTall(chunk.getWorld()) && pos.getY() >= 256) {
            boolean hasCapability = chunk.hasCapability(TallChunkCapability.CAPABILITY, null);
            traceHighY("Chunk.setBlockState", chunk.getWorld(), pos,
                "capability=" + hasCapability, WRITE_TRACE);
        }
        TallChunkData data = getData(chunk, pos);
        if (data == null) return null;
        if (state == null) throw new IllegalArgumentException("Cannot set a null block state");
        World world = chunk.getWorld();
        IBlockState previous = data.getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
        boolean changed = !previous.equals(state);
        // Match vanilla Chunk.setBlockState: a no-op returns null so
        // World.setBlockState does not emit change notifications or report a write.
        if (!changed) return null;
        boolean oldHasTileEntity = previous.getBlock().hasTileEntity(previous);
        boolean newHasTileEntity = state.getBlock().hasTileEntity(state);
        boolean replacingTileEntityBlock = previous.getBlock() != state.getBlock();

        // Remove the old TileEntity before changing the stored block state:
        // World.removeTileEntity may consult the current block state.
        if (changed && oldHasTileEntity && (!newHasTileEntity || replacingTileEntityBlock)) {
            world.removeTileEntity(pos);
        }
        if (world.isRemote) {
            data.setPredictedBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
        } else {
            data.setBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
        }
        if (changed) {
            // Vanilla Chunk's position-keyed map and World tick lists own the
            // live instance; TallChunkData remains the source of block state.
            if (newHasTileEntity) {
                if (!oldHasTileEntity || replacingTileEntityBlock) {
                    TileEntity tileEntity = state.getBlock().createTileEntity(world, state);
                    if (tileEntity != null) world.setTileEntity(pos, tileEntity);
                } else {
                    TileEntity tileEntity = world.getTileEntity(pos);
                    if (tileEntity != null) tileEntity.updateContainingBlockInfo();
                }
            }

            // TallChunkData's capability dirty listener marks the owning
            // chunk on the server. Avoid issuing a duplicate dirty notification.
            TallLightingEvents.scheduleWithNeighbors(world, chunk.x, chunk.z);
            NetworkHandler.sendTallBlockUpdate(world, pos, state, data.getRevision());
        }
        return previous;
    }

    public static int isEmptyBetween(Chunk chunk, int startY, int endY) {
        if (chunk == null || chunk.getWorld() == null || !isTall(chunk.getWorld())) return -1;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int min = Math.max(TallWorldConstants.MIN_Y, Math.min(startY, endY));
        int max = Math.min(TallWorldConstants.MAX_Y_EXCLUSIVE - 1, Math.max(startY, endY));
        if (min > max) return 1;
        int firstSection = min >> 4;
        int lastSection = max >> 4;
        for (int section = firstSection; section <= lastSection; section++) {
            net.minecraft.world.chunk.storage.ExtendedBlockStorage storage =
                data.getStorage().getSection(section);
            if (storage != null && !storage.isEmpty()) return 0;
        }
        return 1;
    }

    public static int getLowestHeight(Chunk chunk) {
        if (chunk == null || chunk.getWorld() == null || !isTall(chunk.getWorld())) return -1;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int lowest = TallWorldConstants.MAX_Y_EXCLUSIVE;
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                lowest = Math.min(lowest, data.getHeightMap().getHeight(x, z));
            }
        }
        return lowest;
    }

    public static BlockPos getPrecipitationHeight(Chunk chunk, BlockPos column) {
        if (chunk == null || column == null || chunk.getWorld() == null
            || !isTall(chunk.getWorld())) return null;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int x = column.getX() & 15, z = column.getZ() & 15;
        int top = data.getHeightMap().getHeight(x, z);
        for (int y = top - 1; y >= TallWorldConstants.MIN_Y; y--) {
            net.minecraft.block.state.IBlockState state = data.getBlockState(x, y, z);
            net.minecraft.block.material.Material material = state.getMaterial();
            if (material.blocksMovement() || material.isLiquid()) {
                return new BlockPos(column.getX(), y + 1, column.getZ());
            }
        }
        return new BlockPos(column.getX(), -1, column.getZ());
    }

    public static int getHeightValue(Chunk chunk, int localX, int localZ) {
        if (chunk == null || chunk.getWorld() == null || !isTall(chunk.getWorld())
            || localX < 0 || localX > 15 || localZ < 0 || localZ > 15) return -1;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        return data.getHeightMap().getHeight(localX, localZ);
    }

    public static int getChunkLightFor(Chunk chunk, EnumSkyBlock type, BlockPos pos) {
        TallChunkData data = getData(chunk, pos);
        if (data == null) return -1;
        int x = pos.getX() & 15, z = pos.getZ() & 15;
        return type == EnumSkyBlock.SKY
            ? data.getSkyLight(x, pos.getY(), z) : data.getBlockLight(x, pos.getY(), z);
    }

    public static int getLight(World world, BlockPos pos) {
        if (!isTall(world) || pos == null || !contains(pos.getY())) return -1;
        // A lighting query must never force-load a chunk as a side effect.
        if (!world.isBlockLoaded(pos)) return 0;
        return getLightValue(world, pos, 0);
    }

    public static int getLightWithNeighbors(World world, BlockPos pos, boolean checkNeighbors) {
        if (!isTall(world) || pos == null || !contains(pos.getY())) return -1;
        if (!world.isBlockLoaded(pos)) return 0;
        IBlockState state = world.getBlockState(pos);
        int amount = world.getSkylightSubtracted();
        if (checkNeighbors && state.useNeighborBrightness()) {
            int value = getLightValue(world, pos.up(), amount);
            value = Math.max(value, getLightValue(world, pos.east(), amount));
            value = Math.max(value, getLightValue(world, pos.west(), amount));
            value = Math.max(value, getLightValue(world, pos.south(), amount));
            value = Math.max(value, getLightValue(world, pos.north(), amount));
            return value;
        }
        return getLightValue(world, pos, amount);
    }

    public static int canSeeSky(World world, BlockPos pos) {
        if (!isTall(world) || pos == null) return -1;
        if (!contains(pos.getY()) || !world.isBlockLoaded(pos)) return 0;
        Chunk chunk = world.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return 0;
        return getChunkLightFor(chunk, EnumSkyBlock.SKY, pos) >= 15 ? 1 : 0;
    }

    public static int getLightFor(World world, EnumSkyBlock type, BlockPos pos) {
        if (!isTall(world) || pos == null || !contains(pos.getY()) || !world.isBlockLoaded(pos)) return -1;
        Chunk chunk = world.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? 0 : getChunkLightFor(chunk, type, pos);
    }

    public static int getCombinedLight(World world, BlockPos pos, int minimumBlockLight) {
        if (!isTall(world) || pos == null || !contains(pos.getY()) || !world.isBlockLoaded(pos)) return -1;
        Chunk chunk = world.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return 0;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int sky = Math.max(0, getLightForExt(world, EnumSkyBlock.SKY, pos));
        int block = Math.max(Math.max(0, Math.min(15, minimumBlockLight)),
            getLightForExt(world, EnumSkyBlock.BLOCK, pos));
        return (sky << 20) | (block << 4);
    }

    /** -1 delegates to vanilla; 1 means the logical relight was queued. */
    public static int checkLight(World world, BlockPos pos) {
        if (!isTall(world) || pos == null || !contains(pos.getY())) return -1;
        TallLightingEvents.scheduleWithNeighbors(world, pos.getX() >> 4, pos.getZ() >> 4);
        return 1;
    }

    public static int checkLightFor(World world, EnumSkyBlock type, BlockPos pos) {
        return checkLight(world, pos);
    }

    public static int getChunkLightSubtracted(Chunk chunk, BlockPos pos, int amount) {
        TallChunkData data = getData(chunk, pos);
        if (data == null) return -1;
        int x = pos.getX() & 15, z = pos.getZ() & 15;
        int sky = Math.max(0, data.getSkyLight(x, pos.getY(), z) - Math.max(0, amount));
        int block = data.getBlockLight(x, pos.getY(), z);
        return Math.max(sky, block);
    }

    public static int canChunkSeeSky(Chunk chunk, BlockPos pos) {
        TallChunkData data = getData(chunk, pos);
        if (data == null) return -1;
        return data.getSkyLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15) >= 15 ? 1 : 0;
    }

    public static int getTopFilledSegment(Chunk chunk) {
        if (chunk == null || chunk.getWorld() == null || !isTall(chunk.getWorld())) return -1;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int highest = 0;
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                highest = Math.max(highest, data.getHeightMap().getHeight(x, z));
            }
        }
        return highest <= 0 ? 0 : ((highest - 1) >> 4) << 4;
    }

    public static int getVerticalRenderSectionCount(World world) {
        return isTall(world) ? TallWorldConstants.SECTION_COUNT : -1;
    }

    public static int getVerticalBuildHeight(World world) {
        return isTall(world) ? TallWorldConstants.MAX_Y_EXCLUSIVE : 256;
    }

    public static IBlockState getWorldBlockState(World world, BlockPos pos) {
        if (!isTall(world) || pos == null || !contains(pos.getY())) return null;
        return world.getBlockState(pos);
    }

    public static int getLightForExt(World world, EnumSkyBlock type, BlockPos pos) {
        if (!isTall(world) || pos == null || !contains(pos.getY()) || !world.isBlockLoaded(pos)) return -1;
        if (world.getBlockState(pos).useNeighborBrightness()) {
            int value = getLightFor(world, type, pos.up());
            if (value < 0) value = type.defaultLightValue;
            int neighbor = getLightFor(world, type, pos.east());
            value = Math.max(value, neighbor < 0 ? type.defaultLightValue : neighbor);
            if (value >= 15) return 15;
            neighbor = getLightFor(world, type, pos.west());
            value = Math.max(value, neighbor < 0 ? type.defaultLightValue : neighbor);
            if (value >= 15) return 15;
            neighbor = getLightFor(world, type, pos.south());
            value = Math.max(value, neighbor < 0 ? type.defaultLightValue : neighbor);
            if (value >= 15) return 15;
            neighbor = getLightFor(world, type, pos.north());
            value = Math.max(value, neighbor < 0 ? type.defaultLightValue : neighbor);
            return value;
        }
        return getLightFor(world, type, pos);
    }

    public static int getActualHeight(World world) {
        return isTall(world) ? TallWorldConstants.MAX_Y_EXCLUSIVE : -1;
    }

    /**
     * Extends the vanilla per-chunk entity-section index for DarkBlades realms.
     * Existing section maps and their contents are preserved.
     */
    @SuppressWarnings("unchecked")
    public static ClassInheritanceMultiMap<Entity>[] expandEntitySections(
        Chunk chunk, World world, ClassInheritanceMultiMap<Entity>[] existing) {
        if (chunk == null || !isTall(world)) return existing;
        int required = getEntitySectionCount(world);
        if (required <= 16 || (existing != null && existing.length >= required)) return existing;

        ClassInheritanceMultiMap<Entity>[] expanded = existing == null
            ? (ClassInheritanceMultiMap<Entity>[]) new ClassInheritanceMultiMap[required]
            : Arrays.copyOf(existing, required);
        for (int section = 0; section < required; section++) {
            if (expanded[section] == null) {
                expanded[section] = new ClassInheritanceMultiMap<Entity>(Entity.class);
            }
        }
        return expanded;
    }

    /** Client-world types are accepted as Object to keep common coremod loading safe. */
    public static int getVerticalRenderSectionCountForRender(Object world) {
        if (!(world instanceof World)) return 16;
        int count = getVerticalRenderSectionCount((World) world);
        return count > 0 ? count : 16;
    }

    public static int getVerticalBuildHeightForRender(Object world) {
        return world instanceof World ? getVerticalBuildHeight((World) world) : 256;
    }

    private static TallChunkData getData(Chunk chunk, BlockPos pos) {
        if (chunk == null || pos == null || chunk.getWorld() == null
            || !isTall(chunk.getWorld()) || !contains(pos.getY())) return null;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        return data;
    }

    private static int getLightValue(World world, BlockPos pos, int skySubtraction) {
        if (pos.getY() < TallWorldConstants.MIN_Y) return 0;
        // A position immediately above the configured ceiling is open sky in
        // skylight dimensions. This matters for useNeighborBrightness blocks
        // in the topmost section (Y=383).
        if (pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE) {
            return world.provider.hasSkyLight()
                ? Math.max(0, 15 - Math.max(0, skySubtraction)) : 0;
        }
        Chunk chunk = world.getChunkProvider().getLoadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        if (chunk == null) return 0;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int x = pos.getX() & 15, z = pos.getZ() & 15;
        int sky = Math.max(0, data.getSkyLight(x, pos.getY(), z) - Math.max(0, skySubtraction));
        return Math.max(sky, data.getBlockLight(x, pos.getY(), z));
    }

    private static boolean contains(int y) {
        return y >= TallWorldConstants.MIN_Y && y < TallWorldConstants.MAX_Y_EXCLUSIVE;
    }

    private static IllegalStateException missingCapability(Chunk chunk) {
        return new IllegalStateException("DarkBlades tall capability missing for chunk "
            + chunk.x + "," + chunk.z + " in dimension " + chunk.getWorld().provider.getDimension());
    }
}
