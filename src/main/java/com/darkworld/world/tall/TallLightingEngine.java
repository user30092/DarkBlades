package com.darkworld.world.tall;

import java.util.ArrayDeque;
import java.util.Queue;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/**
 * Budgeted 24-section lighting solver. A job is advanced in small units so a
 * large light flood cannot monopolize one server/client tick.
 */
public final class TallLightingEngine {
    private static final EnumFacing[] HORIZONTAL = {
        EnumFacing.WEST, EnumFacing.EAST, EnumFacing.NORTH, EnumFacing.SOUTH
    };
    private static final int VOLUME = 16 * 16 * TallWorldConstants.HEIGHT;
    private static final int BOUNDARY_VOLUME = 4 * 16 * TallWorldConstants.HEIGHT;

    private TallLightingEngine() { }

    public static RelightJob createJob(World world, Chunk chunk) {
        if (world == null || chunk == null || !TallWorldAccess.supports(world)) return null;
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        return data == null ? null : new RelightJob(world, chunk, data);
    }

    /** Compatibility entry point; callers should prefer the tick-budgeted job API. */
    public static void relight(World world, Chunk chunk) {
        RelightJob job = createJob(world, chunk);
        while (job != null && !job.step(8192)) { }
    }

    public static final class RelightJob {
        private enum Stage { CLEAR, DIRECT_SKY, EMISSION, BOUNDARY, SKY_FLOOD, BLOCK_FLOOD, DONE }

        private final World world;
        private final Chunk chunk;
        private final TallChunkData data;
        private final TallChunkStorage storage;
        private final TallBlockAccess access;
        private final int baseX, baseZ;
        private final TallChunkData[] neighbors = new TallChunkData[4];
        private final Queue<LightNode> skyQueue = new ArrayDeque<LightNode>();
        private final Queue<LightNode> blockQueue = new ArrayDeque<LightNode>();
        private final long[] initialBoundaryHashes = new long[4];
        private int changedBoundaryMask;
        private Stage stage = Stage.CLEAR;
        private int cursor;

        private RelightJob(World world, Chunk chunk, TallChunkData data) {
            this.world = world;
            this.chunk = chunk;
            this.data = data;
            this.storage = data.getStorage();
            this.access = new TallBlockAccess(world);
            this.baseX = chunk.x << 4;
            this.baseZ = chunk.z << 4;
            data.markDirty();
            for (int i = 0; i < HORIZONTAL.length; i++) {
                EnumFacing side = HORIZONTAL[i];
                int nx = chunk.x + side.getXOffset();
                int nz = chunk.z + side.getZOffset();
                BlockPos check = new BlockPos(nx << 4, 0, nz << 4);
                if (world.isBlockLoaded(check)) {
                    Chunk neighbor = world.getChunkFromChunkCoords(nx, nz);
                    neighbors[i] = neighbor.getCapability(TallChunkCapability.CAPABILITY, null);
                }
                initialBoundaryHashes[i] = boundaryHash(i);
            }
        }

        /**
         * Performs at most budget voxel/queue operations. Returns true when
         * this rebuild is complete. Must be called on the owning world thread.
         */
        public boolean step(int budget) {
            if (budget <= 0) return stage == Stage.DONE;
            int used = 0;
            while (used < budget && stage != Stage.DONE) {
                switch (stage) {
                    case CLEAR:
                        clearOne(cursor++);
                        used++;
                        if (cursor >= VOLUME) advance(Stage.DIRECT_SKY);
                        break;
                    case DIRECT_SKY:
                        if (!storage.hasSkyLight()) {
                            advance(Stage.EMISSION);
                            break;
                        }
                        directSkyOne(cursor++);
                        used++;
                        if (cursor >= VOLUME) advance(Stage.EMISSION);
                        break;
                    case EMISSION:
                        emissionOne(cursor++);
                        used++;
                        if (cursor >= VOLUME) advance(Stage.BOUNDARY);
                        break;
                    case BOUNDARY:
                        boundaryOne(cursor++);
                        used++;
                        if (cursor >= BOUNDARY_VOLUME) advance(Stage.SKY_FLOOD);
                        break;
                    case SKY_FLOOD:
                        used += floodOne(skyQueue, true);
                        if (skyQueue.isEmpty()) advance(Stage.BLOCK_FLOOD);
                        break;
                    case BLOCK_FLOOD:
                        used += floodOne(blockQueue, false);
                        if (blockQueue.isEmpty()) {
                            data.markDirty();
                            for (int side = 0; side < 4; side++) {
                                if (initialBoundaryHashes[side] != boundaryHash(side)) {
                                    changedBoundaryMask |= 1 << side;
                                }
                            }
                            stage = Stage.DONE;
                        }
                        break;
                    default:
                        stage = Stage.DONE;
                        break;
                }
            }
            return stage == Stage.DONE;
        }

        /** Bit mask of horizontal borders whose final light values changed. */
        public int getChangedBoundaryMask() {
            return changedBoundaryMask;
        }

        private long boundaryHash(int sideIndex) {
            EnumFacing side = HORIZONTAL[sideIndex];
            long hash = 0xcbf29ce484222325L;
            for (int y = TallWorldConstants.MIN_Y; y < TallWorldConstants.MAX_Y_EXCLUSIVE; y++) {
                for (int offset = 0; offset < 16; offset++) {
                    int x = side == EnumFacing.WEST ? 0 : side == EnumFacing.EAST ? 15 : offset;
                    int z = side == EnumFacing.NORTH ? 0 : side == EnumFacing.SOUTH ? 15 : offset;
                    int block = storage.getBlockLight(x, y, z);
                    int sky = storage.getSkyLight(x, y, z);
                    hash ^= (block & 15) | ((sky & 15) << 4);
                    hash *= 0x100000001b3L;
                }
            }
            return hash;
        }

        private void advance(Stage next) {
            stage = next;
            cursor = 0;
        }

        private void clearOne(int index) {
            int x = index & 15;
            int z = (index >> 4) & 15;
            int y = index >> 8;
            storage.setBlockLight(x, y, z, 0);
            if (storage.hasSkyLight()) storage.setSkyLight(x, y, z, 0);
        }

        private void directSkyOne(int index) {
            int column = index / TallWorldConstants.HEIGHT;
            int x = column & 15;
            int z = column >> 4;
            int y = TallWorldConstants.MAX_Y_EXCLUSIVE - 1
                - (index % TallWorldConstants.HEIGHT);
            BlockPos pos = new BlockPos(baseX + x, y, baseZ + z);
            int opacity = opacity(pos);
            int previous = index % TallWorldConstants.HEIGHT == 0 ? 15
                : storage.getSkyLight(x, y + 1, z);
            int light = opacity >= 15 ? 0
                : opacity == 0 ? previous : Math.max(0, previous - opacity);
            if (light > 0) {
                storage.setSkyLight(x, y, z, light);
                if (light > 1) skyQueue.add(new LightNode(x, y, z, light));
            }
        }

        private void emissionOne(int index) {
            int x = index & 15;
            int z = (index >> 4) & 15;
            int y = index >> 8;
            BlockPos pos = new BlockPos(baseX + x, y, baseZ + z);
            int emission = emission(pos);
            if (emission > 0) {
                storage.setBlockLight(x, y, z, emission);
                if (emission > 1) blockQueue.add(new LightNode(x, y, z, emission));
            }
        }

        private void boundaryOne(int index) {
            int perSide = 16 * TallWorldConstants.HEIGHT;
            int sideIndex = index / perSide;
            int within = index % perSide;
            TallChunkData neighbor = neighbors[sideIndex];
            if (neighbor == null) return;
            int offset = within / TallWorldConstants.HEIGHT;
            int y = within % TallWorldConstants.HEIGHT;
            EnumFacing side = HORIZONTAL[sideIndex];
            int x = side == EnumFacing.WEST ? 0 : side == EnumFacing.EAST ? 15 : offset;
            int z = side == EnumFacing.NORTH ? 0 : side == EnumFacing.SOUTH ? 15 : offset;
            int nx = side == EnumFacing.WEST ? 15 : side == EnumFacing.EAST ? 0 : offset;
            int nz = side == EnumFacing.NORTH ? 15 : side == EnumFacing.SOUTH ? 0 : offset;
            BlockPos pos = new BlockPos(baseX + x, y, baseZ + z);
            int attenuation = attenuation(pos);
            if (attenuation >= 15) return;

            int block = neighbor.getBlockLight(nx, y, nz) - attenuation;
            if (block > storage.getBlockLight(x, y, z)) {
                storage.setBlockLight(x, y, z, block);
                if (block > 1) blockQueue.add(new LightNode(x, y, z, block));
            }
            if (storage.hasSkyLight() && neighbor.getStorage().hasSkyLight()) {
                int sky = neighbor.getSkyLight(nx, y, nz) - attenuation;
                if (sky > storage.getSkyLight(x, y, z)) {
                    storage.setSkyLight(x, y, z, sky);
                    if (sky > 1) skyQueue.add(new LightNode(x, y, z, sky));
                }
            }
        }

        private int floodOne(Queue<LightNode> queue, boolean sky) {
            if (queue.isEmpty()) return 0;
            LightNode node = queue.remove();
            int current = sky
                ? storage.getSkyLight(node.x, node.y, node.z)
                : storage.getBlockLight(node.x, node.y, node.z);
            if (current != node.light || current <= 1) return 1;

            for (EnumFacing direction : EnumFacing.values()) {
                int x = node.x + direction.getXOffset();
                int y = node.y + direction.getYOffset();
                int z = node.z + direction.getZOffset();
                if (x < 0 || x > 15 || z < 0 || z > 15
                    || !TallWorldHeight.contains(y)) continue;
                BlockPos target = new BlockPos(baseX + x, y, baseZ + z);
                int loss = attenuation(target);
                if (loss >= 15) continue;
                int candidate = current - loss;
                if (candidate <= 0) continue;
                int previous = sky
                    ? storage.getSkyLight(x, y, z)
                    : storage.getBlockLight(x, y, z);
                if (candidate <= previous) continue;
                if (sky) storage.setSkyLight(x, y, z, candidate);
                else storage.setBlockLight(x, y, z, candidate);
                if (candidate > 1) queue.add(new LightNode(x, y, z, candidate));
            }
            return 1;
        }

        private int attenuation(BlockPos pos) {
            int opacity = opacity(pos);
            return opacity >= 15 ? 15 : Math.max(1, opacity);
        }

        private int opacity(BlockPos pos) {
            IBlockState state = access.getBlockState(pos);
            return Math.max(0, Math.min(15, state.getLightOpacity(access, pos)));
        }

        private int emission(BlockPos pos) {
            IBlockState state = access.getBlockState(pos);
            return Math.max(0, Math.min(15, state.getLightValue(access, pos)));
        }
    }

    private static final class LightNode {
        final int x, y, z, light;
        LightNode(int x, int y, int z, int light) {
            this.x = x; this.y = y; this.z = z; this.light = light;
        }
    }
}
