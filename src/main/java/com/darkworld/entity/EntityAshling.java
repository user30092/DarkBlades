package com.darkworld.entity;

import com.darkworld.item.DarkItems;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

public final class EntityAshling extends EntityScavenger {
    public EntityAshling(World world) { super(world); experienceValue = 2; setSize(0.48F, 1.45F); }
    @Override protected double getCombatMoveSpeed() { return 1.05D; }
    @Override protected int getAttackWindupTicks() { return 15; }
    @Override protected int getAttackRecoveryTicks() { return 28; }
    @Override protected double getCombatChaseRange() { return 16.0D; }
    @Override protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(7.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.27D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(1.5D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(16.0D);
    }
    @Override protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (wasRecentlyHit && rand.nextInt(2) == 0) dropItem(DarkItems.ASHEN_CORE, 1);
    }
}
