package com.darkworld.environment;

import com.darkworld.core.WorldData;
import com.darkworld.world.biome.DarkBiomes;
import com.darkworld.world.dimension.DarkDimensions;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/** Persistent, deterministic-per-world regional weather cycle. */
public final class DarkWeatherService {
    private static final int UPDATE_INTERVAL = 200;
    private DarkWeatherService() { }

    public static void tickWorld(World world) {
        if (world == null || world.isRemote
                || world.getTotalWorldTime() % UPDATE_INTERVAL != 0) return;
        Biome[] regions = regionsForDimension(world.provider.getDimension());
        if (regions.length == 0) return;
        WorldData data = WorldData.get(world);
        if (data == null) return;
        for (Biome biome : regions) advanceRegion(world, data, biome);
    }

    private static Biome[] regionsForDimension(int dimension) {
        if (dimension == 0) return new Biome[] {
            DarkBiomes.DEAD_FOREST, DarkBiomes.BLACK_MARSH, DarkBiomes.ASHEN_WASTES,
            DarkBiomes.FORGOTTEN_PLAINS, DarkBiomes.CURSED_MOUNTAINS,
            DarkBiomes.FROSTLANDS, DarkBiomes.ANCIENT_THICKET
        };
        if (dimension == DarkDimensions.ABYSS_ID) return new Biome[] { DarkBiomes.ABYSSAL_REACH };
        if (dimension == DarkDimensions.ASHEN_ID) return new Biome[] { DarkBiomes.ASHEN_LIMIT };
        if (dimension == DarkDimensions.FORGOTTEN_ID) return new Biome[] { DarkBiomes.FORGOTTEN_KINGDOM };
        return new Biome[0];
    }

    private static void advanceRegion(World world, WorldData data, Biome biome) {
        String key = regionKey(biome);
        int remaining = data.getRegionalWeatherTicks(key);
        if (remaining > UPDATE_INTERVAL) {
            data.setRegionalWeather(key, data.getRegionalWeather(key), remaining - UPDATE_INTERVAL);
            return;
        }
        DarkWeatherType next = choose(world, biome, DarkWeatherType.fromId(data.getRegionalWeather(key)));
        int duration = 1200 + world.rand.nextInt(6001);
        data.setRegionalWeather(key, next.getId(), duration);
    }

    private static DarkWeatherType choose(World world, Biome biome, DarkWeatherType previous) {
        int roll = world.rand.nextInt(100);
        if (biome == DarkBiomes.ABYSSAL_REACH) {
            if (roll < 36) return DarkWeatherType.FOG;
            if (roll < 52) return DarkWeatherType.HEAVY_RAIN;
            return DarkWeatherType.CLEAR;
        }
        if (biome == DarkBiomes.ASHEN_LIMIT) {
            if (roll < 34) return DarkWeatherType.ASHFALL;
            if (roll < 54) return DarkWeatherType.FOG;
            return DarkWeatherType.CLEAR;
        }
        if (biome == DarkBiomes.FORGOTTEN_KINGDOM) {
            if (roll < 28) return DarkWeatherType.FOG;
            if (roll < 43) return DarkWeatherType.RAIN;
            return DarkWeatherType.CLEAR;
        }
        if (biome == DarkBiomes.ASHEN_WASTES) {
            if (roll < 18) return DarkWeatherType.ASHFALL;
            if (roll < 28) return DarkWeatherType.FOG;
            return roll < 48 ? DarkWeatherType.CLEAR : DarkWeatherType.ASHFALL;
        }
        if (biome == DarkBiomes.FROSTLANDS || biome == DarkBiomes.CURSED_MOUNTAINS) {
            if (roll < 24) return DarkWeatherType.SNOWSTORM;
            if (roll < 42) return DarkWeatherType.FOG;
            if (roll < 65) return DarkWeatherType.RAIN;
            return DarkWeatherType.CLEAR;
        }
        if (biome == DarkBiomes.BLACK_MARSH) {
            if (roll < 30) return DarkWeatherType.FOG;
            if (roll < 55) return DarkWeatherType.HEAVY_RAIN;
            if (roll < 75) return DarkWeatherType.RAIN;
            return DarkWeatherType.CLEAR;
        }
        if (roll < 12) return DarkWeatherType.FOG;
        if (roll < 32) return DarkWeatherType.RAIN;
        if (roll < 40) return DarkWeatherType.HEAVY_RAIN;
        return DarkWeatherType.CLEAR;
    }

    public static DarkWeatherType getWeather(World world, Biome biome) {
        if (world == null || biome == null) return DarkWeatherType.CLEAR;
        WorldData data = WorldData.get(world);
        return data == null ? DarkWeatherType.CLEAR
            : DarkWeatherType.fromId(data.getRegionalWeather(regionKey(biome)));
    }

    private static String regionKey(Biome biome) {
        ResourceLocation id = biome.getRegistryName();
        return id == null ? "unknown_region" : id.getNamespace() + "_" + id.getPath();
    }
}
