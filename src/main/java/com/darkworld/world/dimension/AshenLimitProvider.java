package com.darkworld.world.dimension;

import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;

public final class AshenLimitProvider extends DarkDimensionProvider {
    @Override protected Biome getRealmBiome() { return DarkBiomes.ASHEN_LIMIT; }
    @Override protected DimensionType getRealmType() { return DarkDimensions.ASHEN_TYPE; }
    @Override protected Vec3d getRealmFog() { return new Vec3d(0.30D, 0.16D, 0.09D); }
    @Override protected long getRealmDayLength() { return 18000L; }
    @Override protected float getRealmCloudHeight() { return 92.0F; }
}
