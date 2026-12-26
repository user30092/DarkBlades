package com.darkworld.world.dimension;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/**
 * Places arrivals near the source coordinates on a verified solid surface.
 * Search is bounded and deterministic so portal travel does not funnel every
 * player into the destination world's origin.
 */
public final class DarkRealmTeleporter extends Teleporter {
    private static final int MAX_SEARCH_RADIUS = 64;
    private static final int RADIAL_STEPS = 16;
    private static final int ANGULAR_SAMPLES = 16;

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
        BlockPos safe = findSafeLanding(entity.posX, entity.posZ);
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

    private BlockPos findSafeLanding(double sourceX, double sourceZ) {
        int anchorX = boundedCoordinate(sourceX);
        int anchorZ = boundedCoordinate(sourceZ);

        BlockPos center = findAt(anchorX, anchorZ);
        if (center != null) return center;

        for (int step = 1; step <= RADIAL_STEPS; step++) {
            int radius = step * (MAX_SEARCH_RADIUS / RADIAL_STEPS);
            for (int sample = 0; sample < ANGULAR_SAMPLES; sample++) {
                double angle = (Math.PI * 2.0D * sample) / ANGULAR_SAMPLES;
                int x = anchorX + (int) Math.round(Math.cos(angle) * radius);
                int z = anchorZ + (int) Math.round(Math.sin(angle) * radius);
                BlockPos safe = findAt(boundedCoordinate(x), boundedCoordinate(z));
                if (safe != null) return safe;
            }
        }

        // Last resort: use the destination spawn column rather than an
        // arbitrary liquid/void column at the source coordinates.
        BlockPos spawn = destination.getSpawnPoint();
        BlockPos safeSpawn = findAt(spawn.getX(), spawn.getZ());
        if (safeSpawn != null) return safeSpawn;
        BlockPos top = destination.getTopSolidOrLiquidBlock(spawn);
        int y = Math.max(2, Math.min(destination.getActualHeight() - 4, top.getY()));
        return new BlockPos(spawn.getX(), y, spawn.getZ());
    }

    private BlockPos findAt(int x, int z) {
        BlockPos top = destination.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z));
        if (top.getY() < 2 || top.getY() >= destination.getActualHeight() - 3) return null;
        BlockPos floor = top.down();
        if (!destination.getBlockState(floor).isSideSolid(destination, floor,
                net.minecraft.util.EnumFacing.UP)
            || !destination.isAirBlock(top)
            || !destination.isAirBlock(top.up())
            || !destination.isAirBlock(top.up(2))) return null;
        return top;
    }

    private static int boundedCoordinate(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return 0;
        return boundedCoordinate((int) Math.floor(value));
    }

    private static int boundedCoordinate(int value) {
        return Math.max(-29999984, Math.min(29999984, value));
    }
}
