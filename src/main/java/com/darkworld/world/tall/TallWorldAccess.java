package com.darkworld.world.tall;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import com.darkworld.network.NetworkHandler;

/**
 * Explicit high-Y block access for systems that opt into the DarkBlades
 * tall-world API. Vanilla World/Chunk block access is not redirected here yet.
 */
public final class TallWorldAccess {
    private TallWorldAccess() { }

    public static boolean supports(World world) {
        return world != null && TallWorldRegistry.isTallDimension(world.provider.getDimension());
    }

    public static TallChunkData getChunkData(World world, int blockX, int blockZ) {
        requireWorld(world);
        Chunk chunk = world.getChunkFromBlockCoords(new BlockPos(blockX, 0, blockZ));
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) {
            throw new IllegalStateException("Tall chunk capability is missing at "
                + (blockX >> 4) + "," + (blockZ >> 4));
        }
        return data;
    }

    public static IBlockState getBlockState(World world, BlockPos pos) {
        requirePosition(world, pos);
        TallChunkData data = getChunkData(world, pos.getX(), pos.getZ());
        return data.getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    public static IBlockState setBlockState(World world, BlockPos pos, IBlockState state) {
        requirePosition(world, pos);
        if (state == null) throw new IllegalArgumentException("Block state cannot be null");
        if (state.getBlock().hasTileEntity(state)) {
            throw new UnsupportedOperationException(
                "TileEntity blocks cannot be placed through TallWorldAccess until the tall TileEntity bridge exists");
        }
        TallChunkData data = getChunkData(world, pos.getX(), pos.getZ());
        IBlockState previous = data.setBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15, state);
        if (!previous.equals(state)) {
            world.notifyBlockUpdate(pos, previous, state, 3);
            NetworkHandler.sendTallBlockUpdate(world, pos, state);
        }
        return previous;
    }

    private static void requirePosition(World world, BlockPos pos) {
        requireWorld(world);
        if (pos == null) throw new IllegalArgumentException("Block position cannot be null");
        TallWorldHeight.requireValid(pos.getY());
    }

    private static void requireWorld(World world) {
        if (!supports(world)) {
            throw new IllegalArgumentException("World is not a DarkBlades tall dimension");
        }
    }
}
