package com.darkworld.world.tall;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.block.Block;
import java.util.List;
import net.minecraft.world.World;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.chunk.Chunk;
import com.darkworld.network.NetworkHandler;

/**
 * Explicit high-Y block access for systems that opt into the DarkBlades
 * tall-world API. The coremod also redirects vanilla World/Chunk access for
 * registered dimensions; this facade remains useful for explicit system calls.
 */
public final class TallWorldAccess {
    private TallWorldAccess() { }

    public static boolean supports(World world) {
        return world != null && TallWorldRegistry.isTallDimension(world.provider.getDimension());
    }

    public static TallChunkData getChunkData(World world, int blockX, int blockZ) {
        requireWorld(world);
        Chunk chunk = world.getChunk(blockX >> 4, blockZ >> 4);
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) {
            throw new IllegalStateException("Tall chunk capability is missing at "
                + (blockX >> 4) + "," + (blockZ >> 4));
        }
        return data;
    }

    /**
     * Reads logical light for the native tall layer. The packed layout matches
     * IBlockAccess#getCombinedLight: sky in bits 20..23, block in bits 4..7.
     */
    public static int getCombinedLight(World world, BlockPos pos, int minimumBlockLight) {
        requirePosition(world, pos);
        TallChunkData data = getChunkData(world, pos.getX(), pos.getZ());
        int block = Math.max(Math.max(0, Math.min(15, minimumBlockLight)),
            data.getBlockLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15));
        int sky = data.getSkyLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
        return (sky << 20) | (block << 4);
    }

    public static int getLightFor(World world, EnumSkyBlock type, BlockPos pos) {
        requirePosition(world, pos);
        TallChunkData data = getChunkData(world, pos.getX(), pos.getZ());
        return type == EnumSkyBlock.SKY
            ? data.getSkyLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15)
            : data.getBlockLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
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
            TallLightingEvents.scheduleWithNeighbors(world, pos.getX() >> 4, pos.getZ() >> 4);
            world.notifyBlockUpdate(pos, previous, state, 3);
            NetworkHandler.sendTallBlockUpdate(world, pos, state, data.getRevision());
        }
        return previous;
    }

    /** Returns the exclusive top Y for one chunk-local column. */
    public static int getColumnTopY(World world, int blockX, int blockZ) {
        TallChunkData data = getChunkData(world, blockX, blockZ);
        return data.getHeightMap().getHeight(blockX & 15, blockZ & 15);
    }

    /**
     * Collects collision boxes from the native tall layer without asking the
     * vanilla Chunk section array for blocks above its 16-section range.
     * Only already-loaded chunks are visited; this method never force-loads.
     */
    public static void addCollisionBoxes(World world, AxisAlignedBB query,
                                         net.minecraft.entity.Entity entity,
                                         List<AxisAlignedBB> output) {
        requireWorld(world);
        if (query == null || output == null) return;
        int minX = floor(query.minX), minY = Math.max(TallWorldConstants.MIN_Y, floor(query.minY));
        int minZ = floor(query.minZ), maxX = floor(query.maxX), maxY =
            Math.min(TallWorldConstants.MAX_Y_EXCLUSIVE - 1, floor(query.maxY)), maxZ = floor(query.maxZ);
        if (minY > maxY) return;

        TallBlockAccess access = new TallBlockAccess(world);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!world.isBlockLoaded(pos)) continue;
                    IBlockState state = getBlockState(world, pos);
                    AxisAlignedBB local = state.getCollisionBoundingBox(access, pos);
                    if (local == null || local == Block.NULL_AABB) continue;
                    AxisAlignedBB collision = local.offset(x, y, z);
                    if (collision.intersects(query)) output.add(collision);
                }
            }
        }
    }

    private static int floor(double value) {
        int integer = (int) value;
        return value < integer ? integer - 1 : integer;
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
