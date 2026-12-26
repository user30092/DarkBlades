package com.darkworld.world.dimension;

import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProviderSingle;

/** Shared daylight-surface provider for the three custom DarkBlades realms. */
public abstract class DarkDimensionProvider extends WorldProviderSurface {
    protected abstract Biome getRealmBiome();
    protected abstract DimensionType getRealmType();
    protected abstract Vec3d getRealmFog();
    protected abstract long getRealmDayLength();
    protected abstract float getRealmCloudHeight();

    @Override
    protected void init() {
        super.init();
        this.biomeProvider = new BiomeProviderSingle(getRealmBiome());
        this.hasSkyLight = true;
        this.setAllowedSpawnTypes(true, true);
    }

    @Override public DimensionType getDimensionType() { return getRealmType(); }
    @Override public int getHeight() { return 384; }
    @Override public int getActualHeight() { return 384; }
    @Override public float calculateCelestialAngle(long worldTime, float partialTicks) {
        long length = Math.max(12000L, getRealmDayLength());
        float phase = (float) ((Math.floorMod(worldTime, length) + partialTicks) / (double) length);
        float angle = phase - 0.25F;
        if (angle < 0.0F) angle += 1.0F;
        if (angle > 1.0F) angle -= 1.0F;
        return angle;
    }
    @Override public float getCloudHeight() { return getRealmCloudHeight(); }
    @Override public Vec3d getFogColor(float celestialAngle, float partialTicks) { return getRealmFog(); }
    @Override public boolean canRespawnHere() { return false; }
    @Override public int getRespawnDimension(net.minecraft.entity.player.EntityPlayerMP player) { return 0; }
}
