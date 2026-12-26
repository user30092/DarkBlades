package com.darkworld.world.settlement;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Server-authoritative proximity discovery; throttled to avoid scanning every tick. */
public final class SettlementDiscoveryEvents {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END
            || event.player == null || event.player.world == null
            || event.player.world.isRemote || event.player.ticksExisted % 20 != 0) return;
        EntityPlayer player = event.player;
        SettlementMapData data = SettlementMapData.get(player.world);
        if (data != null) data.discoverAt(player.world, player.getPosition());
    }
}
