package com.darkworld.environment;

import com.darkworld.core.PlayerData;
import com.darkworld.network.NetworkHandler;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Throttled server-side environmental simulation hooks. */
public final class DarkEnvironmentEvents {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote
                || !(event.player instanceof EntityPlayerMP)
                || event.player.ticksExisted % 20 != 0
                || !event.player.hasCapability(PlayerData.CAPABILITY, null)) return;

        EntityPlayerMP player = (EntityPlayerMP) event.player;
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        if (DarkEnvironmentService.tickPlayer(player, data)) {
            // PlayerDataEvents may have sent its regular snapshot earlier in this same tick.
            NetworkHandler.sendPlayerData(player, data);
        }
    }
}
