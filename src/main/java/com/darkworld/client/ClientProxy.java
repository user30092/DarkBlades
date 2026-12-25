package com.darkworld.client;

import com.darkworld.core.CommonProxy;
import com.darkworld.core.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientProxy extends CommonProxy {
    @Override
    public void handlePlayerDataSync(final double strength, final double agility, final double vitality,
                                     final double intellect, final double willpower, final float corruption,
                                     final float stamina, final float mana, final int level,
                                     final int experience, final int experienceToNextLevel,
                                     final int skillPoints) {
        // Network handlers run off-thread; all player access belongs on the client thread.
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override
            public void run() {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player != null && player.hasCapability(PlayerData.CAPABILITY, null)) {
                    PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
                    data.setAttributes(strength, agility, vitality, intellect, willpower);
                    data.setCorruption(corruption);
                    data.setResourcesFromSync(stamina, mana);
                    data.setProgressionFromSync(level, experience, skillPoints);
                }
            }
        });
    }
}
