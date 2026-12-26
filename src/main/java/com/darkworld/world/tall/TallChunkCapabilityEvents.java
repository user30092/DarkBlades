package com.darkworld.world.tall;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPos;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import com.darkworld.network.NetworkHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.ResourceLocation;

/** Attaches native tall storage to each chunk in a DarkBlades-owned dimension. */
public final class TallChunkCapabilityEvents {
    private static final ResourceLocation ID =
        new ResourceLocation("dark", TallChunkCapability.KEY);

    @SubscribeEvent
    public void attachChunk(AttachCapabilitiesEvent<Chunk> event) {
        Chunk chunk = event.getObject();
        World world = chunk.getWorld();
        if (world == null) return;

        int dimensionId = world.provider.getDimension();
        if (!TallWorldRegistry.isTallDimension(dimensionId)) return;

        event.addCapability(ID, new TallChunkCapability.Provider(
            dimensionId, world.provider.hasSkyLight(), chunk::markDirty));
    }

    @SubscribeEvent
    public void watchChunk(ChunkWatchEvent.Watch event) {
        EntityPlayerMP player = event.getPlayer();
        ChunkPos pos = event.getChunk();
        if (player == null || pos == null || player.world == null) return;
        Chunk chunk = player.world.getChunk(pos.x, pos.z);
        TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
        if (data != null) NetworkHandler.sendTallChunk(player, chunk, data);
    }
}
