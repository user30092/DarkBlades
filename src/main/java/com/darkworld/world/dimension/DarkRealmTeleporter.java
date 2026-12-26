package com.darkworld.world.dimension;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/** Places arrivals on a safe, solid surface instead of relying on vanilla portal geometry. */
public final class DarkRealmTeleporter extends Teleporter {
    private final WorldServer destination;

    public DarkRealmTeleporter(WorldServer destination) {
        super(destination);
        this.destination = destination;
    }

    @Override
    public void placeEntity(net.minecraft.world.World world, Entity entity, float yaw) {
        placeInPortal(entity, yaw);
    }

    @Override
    public void placeInPortal(Entity entity, float rotationYaw) {
        BlockPos safe = findSafeLanding();
        entity.setLocationAndAngles(safe.getX() + 0.5D, safe.getY(), safe.getZ() + 0.5D,
            rotationYaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
        entity.fallDistance = 0.0F;
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, float rotationYaw) {
        placeInPortal(entity, rotationYaw);
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return false;
    }

    private BlockPos findSafeLanding() {
        for (int radius = 0; radius <= 64; radius += 4) {
            for (int attempt = 0; attempt < 16; attempt++) {
                int x = radius == 0 ? 0 : destination.rand.nextInt(radius * 2 + 1) - radius;
                int z = radius == 0 ? 0 : destination.rand.nextInt(radius * 2 + 1) - radius;
                BlockPos top = destination.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
                if (top.getY() < 2 || top.getY() >= destination.getActualHeight() - 3) continue;
                BlockPos floor = top.down();
                if (destination.getBlockState(floor).isSideSolid(destination, floor, net.minecraft.util.EnumFacing.UP)
                    && destination.isAirBlock(top) && destination.isAirBlock(top.up())
                    && destination.isAirBlock(top.up(2))) return top;
            }
        }
        BlockPos fallback = destination.getTopSolidOrLiquidBlock(new BlockPos(0, 0, 0));
        return fallback.up();
    }
}
