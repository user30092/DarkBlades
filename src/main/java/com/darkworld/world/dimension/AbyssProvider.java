package com.darkworld.world.dimension;

import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;

public final class AbyssProvider extends DarkDimensionProvider {
    @Override protected Biome getRealmBiome() { return DarkBiomes.ABYSSAL_REACH; }
    @Override protected DimensionType getRealmType() { return DarkDimensions.ABYSS_TYPE; }
    @Override protected Vec3d getRealmFog() { return new Vec3d(0.075D, 0.035D, 0.11D); }
    @Override protected long getRealmDayLength() { return 36000L; }
    @Override protected float getRealmCloudHeight() { return 156.0F; }
}
