package com.darkworld.combat;

import com.darkworld.item.ItemDarkWeapon;
import com.darkworld.core.PlayerData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumHand;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DarkCombatEvents {
    private static final String RECOVERY_KEY = "dark_attack_recovery";

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote || player.isCreative() || player.isSpectator()) return;
        if (!player.hasCapability(PlayerData.CAPABILITY, null)) return;
        if (!(player.getHeldItem(EnumHand.MAIN_HAND).getItem() instanceof ItemDarkWeapon)) return;

        ItemDarkWeapon weapon = (ItemDarkWeapon) player.getHeldItem(EnumHand.MAIN_HAND).getItem();
        NBTTagCompound persistent = player.getEntityData();
        if (persistent.getInteger(RECOVERY_KEY) > 0) {
            event.setCanceled(true);
            return;
        }
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        if (!data.consumeStamina(weapon.getStaminaCost())) {
            event.setCanceled(true);
            return;
        }
        persistent.setInteger(RECOVERY_KEY, weapon.getRecoveryTicks());
    }
}
