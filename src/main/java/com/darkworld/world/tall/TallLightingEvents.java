package com.darkworld.world.tall;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import com.darkworld.world.tall.TallWorldConstants;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent;

/**
 * Coalescing scheduler with a strict per-world-tick work budget. Each chunk
 * rebuild persists its cursor and light queues between ticks.
 */
public final class TallLightingEvents {
    private static final int MAX_LIGHT_OPERATIONS_PER_TICK = 4096;
    private static final Map<World, LinkedHashSet<Long>> PENDING =
        new WeakHashMap<World, LinkedHashSet<Long>>();
    private static final Map<World, TallLightingEngine.RelightJob> ACTIVE =
        new WeakHashMap<World, TallLightingEngine.RelightJob>();
    private static final Map<World, Long> ACTIVE_KEY = new WeakHashMap<World, Long>();

    public TallLightingEvents() { }

    public static void schedule(World world, int chunkX, int chunkZ) {
        if (world == null || !TallWorldAccess.supports(world)) return;
        LinkedHashSet<Long> queue = PENDING.get(world);
        if (queue == null) {
            queue = new LinkedHashSet<Long>();
            PENDING.put(world, queue);
        }
        queue.add(pack(chunkX, chunkZ));
    }

    public static void scheduleWithNeighbors(World world, int chunkX, int chunkZ) {
        schedule(world, chunkX, chunkZ);
        schedule(world, chunkX - 1, chunkZ);
        schedule(world, chunkX + 1, chunkZ);
        schedule(world, chunkX, chunkZ - 1);
        schedule(world, chunkX, chunkZ + 1);
    }

    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        Chunk chunk = event.getChunk();
        World world = chunk.getWorld();
        if (world != null && TallWorldAccess.supports(world)) {
            scheduleWithNeighbors(world, chunk.x, chunk.z);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        World world = event.getWorld();
        PENDING.remove(world);
        ACTIVE.remove(world);
        ACTIVE_KEY.remove(world);
    }

    @SubscribeEvent
    public void onWorldTick(WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || !TallWorldAccess.supports(world)) return;

        TallLightingEngine.RelightJob job = ACTIVE.get(world);
        if (job == null) {
            LinkedHashSet<Long> queue = PENDING.get(world);
            if (queue == null || queue.isEmpty()) return;
            long key = queue.iterator().next();
            queue.remove(key);
            int chunkX = (int) (key >> 32);
            int chunkZ = (int) key;
            BlockPos check = new BlockPos(chunkX << 4, 0, chunkZ << 4);
            if (!world.isBlockLoaded(check)) {
                if (queue.isEmpty()) PENDING.remove(world);
                return;
            }
            Chunk chunk = world.getChunk(chunkX, chunkZ);
            job = TallLightingEngine.createJob(world, chunk);
            if (job == null) return;
            ACTIVE.put(world, job);
            ACTIVE_KEY.put(world, key);
        }

        Long runningKey = ACTIVE_KEY.get(world);
        if (runningKey != null) {
            int runningX = (int) (runningKey.longValue() >> 32);
            int runningZ = (int) runningKey.longValue();
            if (!world.isBlockLoaded(new BlockPos(runningX << 4, 0, runningZ << 4))) {
                ACTIVE.remove(world);
                ACTIVE_KEY.remove(world);
                return; // the next ChunkEvent.Load will enqueue a fresh rebuild
            }
        }

        if (job.step(MAX_LIGHT_OPERATIONS_PER_TICK)) {
            ACTIVE.remove(world);
            Long key = ACTIVE_KEY.remove(world);
            if (key != null) {
                int chunkX = (int) (key.longValue() >> 32);
                int chunkZ = (int) key.longValue();
                int changed = job.getChangedBoundaryMask();
                if (world.isRemote) {
                    BlockPos from = new BlockPos(chunkX << 4, TallWorldConstants.MIN_Y, chunkZ << 4);
                    BlockPos to = new BlockPos((chunkX << 4) + 15,
                        TallWorldConstants.MAX_Y_EXCLUSIVE - 1, (chunkZ << 4) + 15);
                    world.markBlockRangeForRenderUpdate(from, to);
                }
                if ((changed & 1) != 0) schedule(world, chunkX - 1, chunkZ);
                if ((changed & 2) != 0) schedule(world, chunkX + 1, chunkZ);
                if ((changed & 4) != 0) schedule(world, chunkX, chunkZ - 1);
                if ((changed & 8) != 0) schedule(world, chunkX, chunkZ + 1);
            }
            LinkedHashSet<Long> queue = PENDING.get(world);
            if (queue != null && queue.isEmpty()) PENDING.remove(world);
        }
    }

    private static long pack(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xffffffffL);
    }
}
