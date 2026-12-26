package com.darkworld.world.tall;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent;

/**
 * Main-thread relight scheduler. A single chunk rebuild is processed at the
 * end of each world tick to avoid doing a full 384-high flood during chunk IO.
 */
public final class TallLightingEvents {
    private static final int MAX_CHUNKS_PER_WORLD_TICK = 1;
    private static final Map<World, LinkedHashSet<Long>> PENDING =
        new WeakHashMap<World, LinkedHashSet<Long>>();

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
    public void onWorldTick(WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !TallWorldAccess.supports(event.world)) return;
        LinkedHashSet<Long> queue = PENDING.get(event.world);
        if (queue == null || queue.isEmpty()) return;

        int processed = 0;
        while (processed < MAX_CHUNKS_PER_WORLD_TICK && !queue.isEmpty()) {
            long key = queue.iterator().next();
            queue.remove(key);
            int chunkX = (int) (key >> 32);
            int chunkZ = (int) key;
            BlockPos check = new BlockPos(chunkX << 4, 0, chunkZ << 4);
            if (event.world.isBlockLoaded(check)) {
                Chunk chunk = event.world.getChunkFromChunkCoords(chunkX, chunkZ);
                TallLightingEngine.relight(event.world, chunk);
            }
            processed++;
        }
        if (queue.isEmpty()) PENDING.remove(event.world);
    }

    private static long pack(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xffffffffL);
    }
}
