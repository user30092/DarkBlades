package com.darkworld.entity;

import java.util.List;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import com.darkworld.item.DarkItems;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Fast, fragile scavenger that warns before each melee strike. */
public class EntityScavenger extends EntityMob {
    private int lostSightTicks;
    private int nextPackAlertTick;

    public EntityScavenger(World world) {
        super(world);
        setSize(0.6F, 1.95F);
        experienceValue = 4;
    }

    @Override
    protected void initEntityAI() {
        tasks.addTask(1, new EntityTelegraphedMeleeAI(this, getCombatMoveSpeed(),
                getAttackWindupTicks(), getAttackRecoveryTicks(), getCombatChaseRange()));
        tasks.addTask(5, new EntityAIWander(this, 0.85D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget<EntityPlayer>(this, EntityPlayer.class, true));
    }

    protected double getCombatMoveSpeed() { return 1.18D; }
    protected int getAttackWindupTicks() { return 12; }
    protected int getAttackRecoveryTicks() { return 24; }
    protected double getCombatChaseRange() { return 20.0D; }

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
            if (ticksExisted >= nextPackAlertTick) {
                alertNearbyPack(target);
                nextPackAlertTick = ticksExisted + 60;
            }
        } else {
            lostSightTicks = MathHelper.clamp(lostSightTicks + 10, 0, 120);
            if (lostSightTicks >= 100) {
                setAttackTarget(null);
                lostSightTicks = 0;
            }
        }
    }

    /** Alert at most two nearby members of the same species; no global pack aggro. */
    private void alertNearbyPack(EntityPlayer target) {
        List<EntityScavenger> nearby = world.getEntitiesWithinAABB(EntityScavenger.class,
                getEntityBoundingBox().grow(8.0D));
        int alerted = 0;
        for (EntityScavenger ally : nearby) {
            if (ally == this || ally.getClass() != getClass() || ally.getAttackTarget() != null
                    || !ally.isEntityAlive() || !ally.getEntitySenses().canSee(target)) continue;
            ally.setAttackTarget(target);
            alerted++;
            if (alerted >= 2) break;
        }
    }

    @Override
    public void handleStatusUpdate(byte id) {
        if (id == 4) {
            world.playSound(posX, posY, posZ, net.minecraft.init.SoundEvents.ENTITY_ZOMBIE_AMBIENT,
                    SoundCategory.HOSTILE, 0.55F, 1.45F, false);
            if (world.isRemote) {
                for (int i = 0; i < 7; i++) {
                    double ox = (rand.nextDouble() - 0.5D) * width;
                    double oz = (rand.nextDouble() - 0.5D) * width;
                    world.spawnParticle(EnumParticleTypes.CRIT, posX + ox, posY + height * 0.65D,
                            posZ + oz, 0.0D, 0.08D, 0.0D);
                }
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        if (wasRecentlyHit && rand.nextInt(3) == 0) {
            dropItem(DarkItems.SCAVENGER_MEAT, rand.nextInt(2) + 1);
        }
    }
}
