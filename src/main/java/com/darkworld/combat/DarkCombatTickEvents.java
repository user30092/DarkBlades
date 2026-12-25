package com.darkworld.combat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class DarkCombatTickEvents {
    private static final String RECOVERY_KEY = "dark_attack_recovery";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer player = event.player;
        int remaining = player.getEntityData().getInteger(RECOVERY_KEY);
        if (remaining > 0) player.getEntityData().setInteger(RECOVERY_KEY, remaining - 1);
        if (player instanceof EntityPlayerMP) DarkDodgeService.tick((EntityPlayerMP) player);
    }
}
