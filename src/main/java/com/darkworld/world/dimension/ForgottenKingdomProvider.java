package com.darkworld.world.dimension;

import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.DimensionType;
import net.minecraft.world.biome.Biome;

public final class ForgottenKingdomProvider extends DarkDimensionProvider {
    @Override protected Biome getRealmBiome() { return DarkBiomes.FORGOTTEN_KINGDOM; }
    @Override protected DimensionType getRealmType() { return DarkDimensions.FORGOTTEN_TYPE; }
    @Override protected Vec3d getRealmFog() { return new Vec3d(0.19D, 0.21D, 0.25D); }
    @Override protected long getRealmDayLength() { return 48000L; }
    @Override protected float getRealmCloudHeight() { return 184.0F; }
}
