package com.darkworld.combat;

import com.darkworld.core.PlayerData;
import com.darkworld.item.ItemDarkWeapon;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class DarkCombatEvents {
    private static final String RECOVERY_KEY = "dark_attack_recovery";
    private static final int PARRY_WINDOW_TICKS = 6;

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

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntityLiving().world.isRemote || event.getAmount() <= 0.0F) return;

        // Attribute scaling is deliberately modest: strength improves weapon use,
        // but cannot turn early enemies into irrelevant damage sponges.
        Entity trueSource = event.getSource().getTrueSource();
        if (trueSource instanceof EntityPlayer) {
            EntityPlayer attacker = (EntityPlayer) trueSource;
            if (attacker.hasCapability(PlayerData.CAPABILITY, null)
                    && attacker.getHeldItemMainhand().getItem() instanceof ItemDarkWeapon) {
                double strength = attacker.getCapability(PlayerData.CAPABILITY, null).getStrength();
                float multiplier = 1.0F + (float) Math.min(0.50D, Math.max(0.0D, strength - 1.0D) * 0.01F);
                event.setAmount(event.getAmount() * multiplier);
            }
        }

        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer defender = (EntityPlayer) event.getEntityLiving();
        if (defender.isCreative() || defender.isSpectator()
                || !defender.hasCapability(PlayerData.CAPABILITY, null)
                || !defender.isHandActive()
                || defender.getActiveHand() != EnumHand.MAIN_HAND) return;

        if (!(defender.getActiveItemStack().getItem() instanceof ItemDarkWeapon)) return;
        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof EntityLivingBase) || source == defender) return;
        // A shield-like guard only works against a visible attacker in front.
        Vec3d towardAttacker = source.getPositionVector()
                .subtract(defender.getPositionVector()).normalize();
        if (defender.getLookVec().dotProduct(towardAttacker) < 0.20D) return;

        ItemDarkWeapon weapon = (ItemDarkWeapon) defender.getActiveItemStack().getItem();
        PlayerData data = defender.getCapability(PlayerData.CAPABILITY, null);
        int useTicks = weapon.getMaxItemUseDuration(defender.getActiveItemStack())
                - defender.getItemInUseCount();

        // A correctly timed first six ticks of guard parry one melee hit.
        if (useTicks <= PARRY_WINDOW_TICKS && data.consumeStamina(3.0F)) {
            event.setCanceled(true);
            ((EntityLivingBase) source).addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 20, 0));
            return;
        }

        float incoming = event.getAmount();
        float staminaCost = Math.max(1.0F, incoming * weapon.getGuardEfficiency());
        if (!data.consumeStamina(staminaCost)) return;
        event.setAmount(incoming * (1.0F - weapon.getGuardEfficiency()));
    }
}
