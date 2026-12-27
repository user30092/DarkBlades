package com.darkworld.world.biome;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeDecorator;

/** Shared biome implementation; each biome receives immutable terrain and climate settings. */
public final class DarkBiome extends Biome {
    @Override
    public BiomeDecorator createBiomeDecorator() {
        return new DarkBiomeDecorator();
    }

    public DarkBiome(String name, BiomeProperties properties, boolean dry,
                     net.minecraft.block.state.IBlockState surface,
                     net.minecraft.block.state.IBlockState filler) {
        super(properties);
        setRegistryName("dark", name);
        topBlock = surface;
        fillerBlock = filler;
    }

    public static DarkBiome create(String name, float temperature, float rainfall,
                                   float baseHeight, float heightVariation, int waterColor,
                                   boolean dry, net.minecraft.block.state.IBlockState surface,
                                   net.minecraft.block.state.IBlockState filler) {
        BiomeProperties properties = new BiomeProperties(name)
            .setTemperature(temperature).setRainfall(rainfall)
            .setBaseHeight(baseHeight).setHeightVariation(heightVariation)
            .setWaterColor(waterColor);
        if (dry) properties.setRainDisabled();
        return new DarkBiome(name, properties, dry, surface, filler);
    }
}
