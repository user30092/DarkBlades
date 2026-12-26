package com.darkworld.world.tall;

import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * Rebuilds the logical 384-high light arrays for one already-loaded chunk.
 *
 * <p>The pass is deliberately chunk-local: it never loads neighboring chunks.
 * Existing loaded neighbors are used as boundary sources. Chunk load and
 * block-mutation events enqueue adjacent chunks for reconciliation.</p>
 */
public final class TallLightingEngine {
    private static final EnumFacing[] DIRECTIONS = EnumFacing.values();

    private TallLightingEngine() { }

    public static void relight(World world, Chunk chunk) {
        if (world == null || chunk == null || !TallWorldAccess.supports(world)) return;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data == null) return;

        TallChunkStorage storage = data.getStorage();
        TallBlockAccess access = new TallBlockAccess(world);
        Queue<LightNode> skyQueue = new ArrayDeque<LightNode>();
        Queue<LightNode> blockQueue = new ArrayDeque<LightNode>();
        int baseX = chunk.x << 4;
        int baseZ = chunk.z << 4;

        // Preserve the previous arrays only long enough to make this operation
        // a complete rebuild; all 24 sections are then reconciled from sources.
        for (int y = TallWorldConstants.MIN_Y; y < TallWorldConstants.MAX_Y_EXCLUSIVE; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    storage.setBlockLight(x, y, z, 0);
                    if (storage.hasSkyLight()) storage.setSkyLight(x, y, z, 0);
                }
            }
        }

        // Direct skylight is a vertical column calculation, not a blanket 15.
        if (storage.hasSkyLight()) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int light = 15;
                    for (int y = TallWorldConstants.MAX_Y_EXCLUSIVE - 1;
                         y >= TallWorldConstants.MIN_Y; y--) {
                        BlockPos pos = new BlockPos(baseX + x, y, baseZ + z);
                        int opacity = opacity(access, pos);
                        if (opacity >= 15) light = 0;
                        else if (opacity > 0) light = Math.max(0, light - opacity);
                        if (light > 0) {
                            storage.setSkyLight(x, y, z, light);
                            if (light > 1) skyQueue.add(new LightNode(x, y, z, light));
                        }
                    }
                }
            }
        }

        // Emission is independent of skylight and seeds the block-light flood.
        for (int y = TallWorldConstants.MIN_Y; y < TallWorldConstants.MAX_Y_EXCLUSIVE; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockPos pos = new BlockPos(baseX + x, y, baseZ + z);
                    int emission = emission(access, pos);
                    if (emission > 0) {
                        storage.setBlockLight(x, y, z, emission);
                        if (emission > 1) blockQueue.add(new LightNode(x, y, z, emission));
                    }
                }
            }
        }

        seedLoadedBoundary(world, chunk, access, storage, skyQueue, blockQueue);
        propagate(access, storage, baseX, baseZ, skyQueue, true);
        propagate(access, storage, baseX, baseZ, blockQueue, false);
        data.markDirty();
    }

    private static void seedLoadedBoundary(World world, Chunk chunk, TallBlockAccess access,
            TallChunkStorage storage, Queue<LightNode> skyQueue, Queue<LightNode> blockQueue) {
        int chunkX = chunk.x;
        int chunkZ = chunk.z;
        for (EnumFacing side : DIRECTIONS) {
            if (side.getAxis() == EnumFacing.Axis.Y) continue;
            int neighborChunkX = chunkX + side.getXOffset();
            int neighborChunkZ = chunkZ + side.getZOffset();
            BlockPos loadCheck = new BlockPos(neighborChunkX << 4, 0, neighborChunkZ << 4);
            if (!world.isBlockLoaded(loadCheck)) continue;
            Chunk neighbor = world.getChunkFromChunkCoords(neighborChunkX, neighborChunkZ);
            TallChunkData neighborData = neighbor.getCapability(TallChunkCapability.CAPABILITY, null);
            if (neighborData == null) continue;

            for (int y = TallWorldConstants.MIN_Y; y < TallWorldConstants.MAX_Y_EXCLUSIVE; y++) {
                for (int offset = 0; offset < 16; offset++) {
                    int x = side == EnumFacing.WEST ? 0 : side == EnumFacing.EAST ? 15 : offset;
                    int z = side == EnumFacing.NORTH ? 0 : side == EnumFacing.SOUTH ? 15 : offset;
                    int neighborX = side == EnumFacing.WEST ? 15 : side == EnumFacing.EAST ? 0 : offset;
                    int neighborZ = side == EnumFacing.NORTH ? 15 : side == EnumFacing.SOUTH ? 0 : offset;
                    BlockPos pos = new BlockPos((chunk.x << 4) + x, y, (chunk.z << 4) + z);
                    int attenuation = Math.max(1, opacity(access, pos));
                    int block = neighborData.getBlockLight(neighborX, y, neighborZ) - attenuation;
                    if (block > storage.getBlockLight(x, y, z)) {
                        storage.setBlockLight(x, y, z, block);
                        if (block > 1) blockQueue.add(new LightNode(x, y, z, block));
                    }
                    if (storage.hasSkyLight() && neighborData.getStorage().hasSkyLight()) {
                        int sky = neighborData.getSkyLight(neighborX, y, neighborZ) - attenuation;
                        if (sky > storage.getSkyLight(x, y, z)) {
                            storage.setSkyLight(x, y, z, sky);
                            if (sky > 1) skyQueue.add(new LightNode(x, y, z, sky));
                        }
                    }
                }
            }
        }
    }

    private static void propagate(TallBlockAccess access, TallChunkStorage storage,
            int baseX, int baseZ, Queue<LightNode> queue, boolean sky) {
        while (!queue.isEmpty()) {
            LightNode node = queue.remove();
            int current = sky
                ? storage.getSkyLight(node.x, node.y, node.z)
                : storage.getBlockLight(node.x, node.y, node.z);
            if (current != node.light || current <= 1) continue;

            for (EnumFacing direction : DIRECTIONS) {
                int x = node.x + direction.getXOffset();
                int y = node.y + direction.getYOffset();
                int z = node.z + direction.getZOffset();
                if (x < 0 || x > 15 || z < 0 || z > 15
                    || !TallWorldHeight.contains(y)) continue;

                BlockPos target = new BlockPos(baseX + x, y, baseZ + z);
                int candidate = current - Math.max(1, opacity(access, target));
                if (candidate <= 0) continue;
                int previous = sky
                    ? storage.getSkyLight(x, y, z)
                    : storage.getBlockLight(x, y, z);
                if (candidate <= previous) continue;
                if (sky) storage.setSkyLight(x, y, z, candidate);
                else storage.setBlockLight(x, y, z, candidate);
                if (candidate > 1) queue.add(new LightNode(x, y, z, candidate));
            }
        }
    }

    private static int opacity(TallBlockAccess access, BlockPos pos) {
        IBlockState state = access.getBlockState(pos);
        return Math.max(0, Math.min(15, state.getLightOpacity(access, pos)));
    }

    private static int emission(TallBlockAccess access, BlockPos pos) {
        IBlockState state = access.getBlockState(pos);
        return Math.max(0, Math.min(15, state.getLightValue(access, pos)));
    }

    private static final class LightNode {
        final int x, y, z, light;
        LightNode(int x, int y, int z, int light) {
            this.x = x; this.y = y; this.z = z; this.light = light;
        }
    }
}
