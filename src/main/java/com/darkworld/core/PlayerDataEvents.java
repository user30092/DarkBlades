package com.darkworld.core;

import com.darkworld.item.ItemDarkWeapon;
import com.darkworld.network.NetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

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
        EntityPlayer player = event.player;
        if (!player.hasCapability(PlayerData.CAPABILITY, null)) return;
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        boolean guarding = player.isHandActive()
                && player.getActiveItemStack().getItem() instanceof ItemDarkWeapon;

        if (player.isSprinting()) {
            if (player.ticksExisted % 2 == 0 && !data.consumeStamina(0.25F))
                player.setSprinting(false);
        } else if (player.ticksExisted % 10 == 0) {
            // Guard upkeep must not be offset by the normal stamina regeneration.
            data.regenerateResources(guarding ? 0.0F : 2.0F, 1.0F);
        }
        if (player.ticksExisted % 20 == 0) sync(player);
        if (player.ticksExisted % 100 == 0) syncWeather(player);
    }

    private void sync(EntityPlayer player) {
        if (player instanceof EntityPlayerMP && player.hasCapability(PlayerData.CAPABILITY, null))
            NetworkHandler.sendPlayerData((EntityPlayerMP) player, player.getCapability(PlayerData.CAPABILITY, null));
    }
    private void syncWeather(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) NetworkHandler.sendWeather((EntityPlayerMP) player);
    }
}
