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

    @Override
    protected void init() {
        super.init();
        this.biomeProvider = new BiomeProviderSingle(getRealmBiome());
        this.hasSkyLight = true;
        this.setAllowedSpawnTypes(true, true);
    }

    @Override public DimensionType getDimensionType() { return getRealmType(); }
    @Override public Vec3d getFogColor(float celestialAngle, float partialTicks) { return getRealmFog(); }
    @Override public boolean canRespawnHere() { return false; }
    @Override public int getRespawnDimension(net.minecraft.entity.player.EntityPlayerMP player) { return 0; }
}
