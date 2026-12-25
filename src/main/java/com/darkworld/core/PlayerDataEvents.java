package com.darkworld.core;

import com.darkworld.network.NetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraft.util.ResourceLocation;

public final class PlayerDataEvents {
    private static final ResourceLocation KEY = new ResourceLocation("dark", "player_data");

    @SubscribeEvent
    public void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) event.addCapability(KEY, new PlayerData.Provider());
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
    @SubscribeEvent public void onLogin(PlayerLoggedInEvent event) { sync(event.player); syncWeather(event.player); }
    @SubscribeEvent public void onRespawn(PlayerRespawnEvent event) { sync(event.player); syncWeather(event.player); }
    @SubscribeEvent public void onDimensionChange(PlayerChangedDimensionEvent event) { sync(event.player); syncWeather(event.player); }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote
                || !(event.player instanceof EntityPlayerMP)) return;
        if (!event.player.hasCapability(PlayerData.CAPABILITY, null)) return;
        PlayerData data = event.player.getCapability(PlayerData.CAPABILITY, null);
        if (event.player.isSprinting()) {
            if (event.player.ticksExisted % 2 == 0 && !data.consumeStamina(0.25F))
                event.player.setSprinting(false);
        } else if (event.player.ticksExisted % 10 == 0) data.regenerateResources(2.0F, 1.0F);
        if (event.player.ticksExisted % 20 == 0) sync(event.player);
        if (event.player.ticksExisted % 100 == 0) syncWeather(event.player);
    }
    private void sync(EntityPlayer player) {
        if (player instanceof EntityPlayerMP && player.hasCapability(PlayerData.CAPABILITY, null))
            NetworkHandler.sendPlayerData((EntityPlayerMP) player, player.getCapability(PlayerData.CAPABILITY, null));
    }
    private void syncWeather(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) NetworkHandler.sendWeather((EntityPlayerMP) player);
    }
}
