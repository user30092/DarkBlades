package com.darkworld.world.biome;

import java.util.Random;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeDecorator;

/**
 * Suppresses vanilla biome decoration for DarkBlades regions.
 *
 * The main-world feature pipeline is owned by DarkWorldGeneration: authored
 * geology, ore veins, trees, ground cover, ruins, settlements and landmarks.
 * Keeping this decorator empty prevents accidental vanilla ore, tree, flower,
 * grass, dungeon and random patch generation from leaking into new worlds.
 */
public final class DarkBiomeDecorator extends BiomeDecorator {
    @Override
    public void decorate(World world, Random random, Biome biome, BlockPos position) {
        // Intentionally empty. DarkBlades registers all region features explicitly.
    }
}
