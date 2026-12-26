package com.darkworld.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.MathHelper;

/**
 * Melee AI with a server-driven, readable wind-up. The target is rechecked at
 * impact so turning away, breaking line of sight or leaving reach defeats it.
 */
public final class EntityTelegraphedMeleeAI extends EntityAIBase {
    private final EntityLiving attacker;
    private final double movementSpeed;
    private final int windupTicks;
    private final int recoveryTicks;
    private final double maxChaseDistanceSq;
    private int windup;
    private int recovery;
    private int repathDelay;

    public EntityTelegraphedMeleeAI(EntityLiving attacker, double movementSpeed,
            int windupTicks, int recoveryTicks, double maxChaseDistance) {
        this.attacker = attacker;
        this.movementSpeed = movementSpeed;
        this.windupTicks = Math.max(1, windupTicks);
        this.recoveryTicks = Math.max(1, recoveryTicks);
        this.maxChaseDistanceSq = maxChaseDistance * maxChaseDistance;
        setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = attacker.getAttackTarget();
        return target != null && target.isEntityAlive()
                && attacker.getDistanceSq(target) <= maxChaseDistanceSq;
    }

    @Override
    public boolean shouldContinueExecuting() {
        EntityLivingBase target = attacker.getAttackTarget();
        return target != null && target.isEntityAlive()
                && attacker.getDistanceSq(target) <= maxChaseDistanceSq;
    }

    @Override
    public void startExecuting() {
        windup = 0;
        recovery = 0;
        repathDelay = 0;
    }

    @Override
    public void resetTask() {
        attacker.getNavigator().clearPath();
        windup = 0;
        recovery = 0;
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = attacker.getAttackTarget();
        if (target == null || !target.isEntityAlive()) {
            attacker.getNavigator().clearPath();
            windup = 0;
            return;
        }

        attacker.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        double distanceSq = attacker.getDistanceSq(target);
        double reachSq = getAttackReachSq(target);

        if (recovery > 0) {
            recovery--;
            attacker.getNavigator().clearPath();
            return;
        }

        if (windup > 0) {
            windup--;
            attacker.getNavigator().clearPath();
            if (windup == 0) {
                // A wind-up is only a warning; the final hit still needs a clear,
                // current line of sight and a target inside the attack reach.
                if (distanceSq <= reachSq && attacker.getEntitySenses().canSee(target)) {
                    attacker.swingArm(net.minecraft.util.EnumHand.MAIN_HAND);
                    attacker.attackEntityAsMob(target);
                }
                recovery = recoveryTicks;
            }
            return;
        }

        if (distanceSq <= reachSq && attacker.getEntitySenses().canSee(target)) {
            windup = windupTicks;
            attacker.getNavigator().clearPath();
            attacker.world.setEntityState(attacker, (byte) 4);
            return;
        }

        if (repathDelay-- <= 0) {
            repathDelay = 8;
            attacker.getNavigator().tryMoveToEntityLiving(target, movementSpeed);
        }
    }

    private double getAttackReachSq(EntityLivingBase target) {
        float width = attacker.width * 2.0F;
        return width * width + target.width;
    }
}
