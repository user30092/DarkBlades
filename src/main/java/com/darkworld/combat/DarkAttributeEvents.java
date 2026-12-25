package com.darkworld.combat;

import com.darkworld.core.PlayerData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.UUID;

/** Applies bounded, server-authoritative gameplay effects from character attributes. */
public final class DarkAttributeEvents {
    private static final UUID AGILITY_MODIFIER_ID =
            UUID.fromString("2b8a4c10-4f20-4e31-9c2a-0a6d9d4c1101");
    private static final UUID VITALITY_MODIFIER_ID =
            UUID.fromString("2b8a4c10-4f20-4e31-9c2a-0a6d9d4c1102");
    private static final String AGILITY_NAME = "dark.agility";
    private static final String VITALITY_NAME = "dark.vitality";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.END || player.world.isRemote
                || player.ticksExisted % 20 != 0
                || !player.hasCapability(PlayerData.CAPABILITY, null)) return;

        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        double agilityBonus = Math.min(0.25D, Math.max(0.0D, data.getAgility() - 1.0D) * 0.0025D);
        double vitalityBonus = Math.min(20.0D, Math.max(0.0D, data.getVitality() - 1.0D) * 0.5D);
        replaceModifier(player.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED),
                AGILITY_MODIFIER_ID, AGILITY_NAME, agilityBonus, 1);
        replaceModifier(player.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH),
                VITALITY_MODIFIER_ID, VITALITY_NAME, vitalityBonus, 0);
        float maxHealth = player.getMaxHealth();
        if (player.getHealth() > maxHealth) player.setHealth(maxHealth);
    }

    @SubscribeEvent
    public void onPlayerDamage(LivingHurtEvent event) {
        if (event.getAmount() <= 0.0F || event.getSource().getTrueSource() == null
                || !(event.getSource().getTrueSource() instanceof EntityPlayer)) return;
        EntityPlayer attacker = (EntityPlayer) event.getSource().getTrueSource();
        if (!attacker.hasCapability(PlayerData.CAPABILITY, null)) return;
        PlayerData data = attacker.getCapability(PlayerData.CAPABILITY, null);
        float bonus = (float) Math.min(0.50D,
                Math.max(0.0D, data.getStrength() - 1.0D) * 0.01D);
        if (bonus > 0.0F) event.setAmount(event.getAmount() * (1.0F + bonus));
    }

    private static void replaceModifier(IAttributeInstance attribute, UUID id,
            String name, double amount, int operation) {
        if (attribute == null) return;
        AttributeModifier current = attribute.getModifier(id);
        if (current != null) {
            if (Math.abs(current.getAmount() - amount) < 0.000001D
                    && current.getOperation() == operation) return;
            attribute.removeModifier(current);
        }
        if (amount > 0.0D) attribute.applyModifier(
                new AttributeModifier(id, name, amount, operation).setSaved(false));
    }
}
