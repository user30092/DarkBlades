package com.darkworld.core;

import com.darkworld.network.NetworkHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

/** Server-authoritative public entry points for progression rewards and allocation. */
public final class PlayerProgressionService {
    private PlayerProgressionService() { }

    public static boolean awardExperience(EntityPlayer player, int amount) {
        if (!(player instanceof EntityPlayerMP) || player.world.isRemote || amount <= 0
                || !player.hasCapability(PlayerData.CAPABILITY, null)) return false;
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        int oldLevel = data.getLevel();
        int oldExperience = data.getExperience();
        data.addExperience(amount);
        if (oldLevel == data.getLevel() && oldExperience == data.getExperience()) return false;
        NetworkHandler.sendPlayerData((EntityPlayerMP) player, data);
        return true;
    }

    public static boolean upgradeAttribute(EntityPlayer player, PlayerAttribute attribute) {
        if (!(player instanceof EntityPlayerMP) || player.world.isRemote
                || !player.hasCapability(PlayerData.CAPABILITY, null)) return false;
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        if (!data.upgradeAttribute(attribute)) return false;
        NetworkHandler.sendPlayerData((EntityPlayerMP) player, data);
        return true;
    }
}
