package com.darkworld.entity;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.ai.EntityAIAttackMelee;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * First low-tier DarkBlades hostile. It pressures isolated survivors but abandons
 * a chase when the player creates enough distance or breaks sight for long enough.
 */
public final class EntityScavenger extends EntityMob {
    private int lostSightTicks;

    public EntityScavenger(World world) {
        super(world);
        setSize(0.6F, 1.95F);
        experienceValue = 4;
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(1, new EntityAIAttackMelee(this, 1.18D, false));
        tasks.addTask(5, new EntityAIWander(this, 0.85D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(14.0D);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(3.0D);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(20.0D);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.0D);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote || ticksExisted % 10 != 0) return;

        EntityPlayer target = getAttackTarget() instanceof EntityPlayer
                ? (EntityPlayer) getAttackTarget() : null;
        if (target == null) {
            lostSightTicks = 0;
            return;
        }

        if (!target.isEntityAlive() || getDistanceSq(target) > 24.0D * 24.0D) {
            setAttackTarget(null);
            lostSightTicks = 0;
            return;
        }

        if (getEntitySenses().canSee(target)) {
            lostSightTicks = 0;
        } else {
            lostSightTicks = MathHelper.clamp(lostSightTicks + 10, 0, 120);
            if (lostSightTicks >= 100) {
                setAttackTarget(null);
                lostSightTicks = 0;
            }
        }
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (wasRecentlyHit && rand.nextInt(3) == 0) {
            dropItem(Items.ROTTEN_FLESH, rand.nextInt(2) + 1);
        }
    }
}
