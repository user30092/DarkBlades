package com.darkworld.core;

import com.darkworld.network.NetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraft.util.ResourceLocation;

public final class PlayerDataEvents {
    private static final ResourceLocation KEY = new ResourceLocation("dark", "player_data");

    @SubscribeEvent
    public void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(KEY, new PlayerData.Provider());
        }
    }

    @SubscribeEvent
    public void onClone(Clone event) {
        if (event.getOriginal().hasCapability(PlayerData.CAPABILITY, null)
                && event.getEntityPlayer().hasCapability(PlayerData.CAPABILITY, null)) {
            PlayerData original = event.getOriginal().getCapability(PlayerData.CAPABILITY, null);
            PlayerData replacement = event.getEntityPlayer().getCapability(PlayerData.CAPABILITY, null);
            replacement.deserializeNBT(original.serializeNBT());
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public void onRespawn(PlayerRespawnEvent event) {
        sync(event.player);
    }

    @SubscribeEvent
    public void onDimensionChange(PlayerChangedDimensionEvent event) {
        sync(event.player);
    }

    private void sync(EntityPlayer player) {
        if (player instanceof EntityPlayerMP && player.hasCapability(PlayerData.CAPABILITY, null)) {
            NetworkHandler.sendPlayerData((EntityPlayerMP) player,
                player.getCapability(PlayerData.CAPABILITY, null));
        }
    }
}
