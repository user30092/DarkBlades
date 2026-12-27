package com.darkworld.entity;

import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;

/** Moves a settlement resident between its work point by day and home point by night. */
public final class EntityAISettlementRoutine extends EntityAIBase {
    private final EntitySettlementNPC resident;
    private BlockPos target;
    private int retryDelay;

    public EntityAISettlementRoutine(EntitySettlementNPC resident) {
        this.resident = resident;
        setMutexBits(1);
    }

    private BlockPos scheduledTarget() {
        return SettlementRoutineSchedule.isWorkingHours(
                resident.world.getWorldTime(), resident.getProfession())
                ? resident.getWorkPosition() : resident.getHomePosition();
    }

    @Override
    public boolean shouldExecute() {
        if (!resident.hasRoutinePositions() || !resident.isEntityAlive()) return false;
        BlockPos next = scheduledTarget();
        return resident.getDistanceSqToCenter(next) > 4.0D && resident.ticksExisted % 20 == 0;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (target == null || !resident.hasRoutinePositions() || !resident.isEntityAlive()) return false;
        if (!target.equals(scheduledTarget())) return false;
        return resident.getDistanceSqToCenter(target) > 4.0D;
    }

    @Override
    public void startExecuting() {
        target = scheduledTarget();
        retryDelay = 0;
        moveToTarget();
    }

    @Override
    public void resetTask() {
        resident.getNavigator().clearPath();
        target = null;
        retryDelay = 0;
    }

    @Override
    public void updateTask() {
        BlockPos next = scheduledTarget();
        if (!next.equals(target)) {
            target = next;
            retryDelay = 0;
            moveToTarget();
            return;
        }
        if (resident.getNavigator().noPath()
                && resident.getDistanceSqToCenter(target) > 4.0D) {
            if (retryDelay-- <= 0) {
                retryDelay = 40;
                moveToTarget();
            }
        }
    }

    private void moveToTarget() {
        if (target != null) {
            resident.getNavigator().tryMoveToXYZ(
                    target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 0.65D);
        }
    }
}
