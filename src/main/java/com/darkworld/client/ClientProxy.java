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
    public void handlePlayerDataSync(double strength, double agility, double vitality,
                                     double intellect, double willpower, float corruption) {
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (player != null && player.hasCapability(PlayerData.CAPABILITY, null)) {
            PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
            data.setAttributes(strength, agility, vitality, intellect, willpower);
            data.setCorruption(corruption);
        }
    }
}
