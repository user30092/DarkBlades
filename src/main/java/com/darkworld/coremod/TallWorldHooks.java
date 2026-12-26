package com.darkworld.coremod;

import com.darkworld.network.NetworkHandler;
import com.darkworld.world.tall.TallChunkCapability;
import com.darkworld.world.tall.TallChunkData;
import com.darkworld.world.tall.TallLightingEvents;
import com.darkworld.world.tall.TallWorldConstants;
import com.darkworld.world.tall.TallWorldRegistry;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/** Runtime bridge invoked by the coremod transformer. */
public final class TallWorldHooks {
    private TallWorldHooks() { }

    public static boolean isTall(World world) {
        return world != null && world.provider != null
            && TallWorldRegistry.isTallDimension(world.provider.getDimension());
    }

    public static int isOutsideBuildHeight(World world, BlockPos pos) {
        if (!isTall(world) || pos == null) return -1;
        return isOutsideBuildHeight(pos.getY()) ? 1 : 0;
    }
    public static boolean isOutsideBuildHeight(int y) {
        return y < TallWorldConstants.MIN_Y || y >= TallWorldConstants.MAX_Y_EXCLUSIVE;
    }

    public static IBlockState getBlockState(Chunk chunk, BlockPos pos) {
        TallChunkData data = getData(chunk, pos);
        return data == null ? null : data.getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    public static IBlockState setBlockState(Chunk chunk, BlockPos pos, IBlockState state) {
        TallChunkData data = getData(chunk, pos);
        if (data == null) return null;
        if (state == null) throw new IllegalArgumentException("Cannot set a null block state");
        if (state.getBlock().hasTileEntity(state)) {
            throw new UnsupportedOperationException("Tall TileEntity lifecycle is not implemented at " + pos);
        }
        IBlockState previous = data.setBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
        if (!previous.equals(state)) {
            World world = chunk.getWorld();
            TallLightingEvents.scheduleWithNeighbors(world, chunk.x, chunk.z);
            NetworkHandler.sendTallBlockUpdate(world, pos, state);
        }
        return previous;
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

    public static int getLightFor(World world, EnumSkyBlock type, BlockPos pos) {
        if (!isTall(world) || pos == null || !contains(pos.getY())) return -1;
        return getChunkLightFor(world.getChunkFromBlockCoords(pos), type, pos);
    }

    public static int getCombinedLight(World world, BlockPos pos, int minimumBlockLight) {
        if (!isTall(world) || pos == null || !contains(pos.getY())) return -1;
        Chunk chunk = world.getChunkFromBlockCoords(pos);
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        int x = pos.getX() & 15, z = pos.getZ() & 15;
        int block = Math.max(Math.max(0, Math.min(15, minimumBlockLight)),
            data.getBlockLight(x, pos.getY(), z));
        return (data.getSkyLight(x, pos.getY(), z) << 20) | (block << 4);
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

    public static int getActualHeight(World world) {
        return isTall(world) ? TallWorldConstants.MAX_Y_EXCLUSIVE : -1;
    }

    private static TallChunkData getData(Chunk chunk, BlockPos pos) {
        if (chunk == null || pos == null || chunk.getWorld() == null
            || !isTall(chunk.getWorld()) || !contains(pos.getY())) return null;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) throw missingCapability(chunk);
        return data;
    }

    private static boolean contains(int y) {
        return y >= TallWorldConstants.MIN_Y && y < TallWorldConstants.MAX_Y_EXCLUSIVE;
    }

    private static IllegalStateException missingCapability(Chunk chunk) {
        return new IllegalStateException("DarkBlades tall capability missing for chunk "
            + chunk.x + "," + chunk.z + " in dimension " + chunk.getWorld().provider.getDimension());
    }
}
