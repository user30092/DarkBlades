package com.darkworld.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.world.World;

/** Small marsh ambusher: quicker approach, modest damage and a longer warning. */
public final class EntityMarshVermin extends EntityScavenger {
    public EntityMarshVermin(World world) {
        super(world);
        experienceValue = 3;
        setSize(0.52F, 1.35F);
    }

    @Override protected double getCombatMoveSpeed() { return 1.28D; }
    @Override protected int getAttackWindupTicks() { return 18; }
    @Override protected int getAttackRecoveryTicks() { return 30; }
    @Override protected double getCombatChaseRange() { return 14.0D; }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(9.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.36D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(2.0D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(14.0D);
    }
}
