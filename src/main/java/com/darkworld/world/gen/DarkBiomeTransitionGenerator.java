package com.darkworld.world.gen;

import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.Random;

/** Deterministic, surface-only material blending near regional biome borders. */
public final class DarkBiomeTransitionGenerator implements IWorldGenerator {
    private static final int[] SAMPLE_DISTANCES = {8, 16};

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;
        long seed = world.getSeed();

        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                int x = baseX + localX;
                int z = baseZ + localZ;
                BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
                if (surface.getY() < 2) continue;
                Biome current = world.getBiome(surface);
                Biome border = nearestBorderBiome(world, x, z, current);
                if (border == null) continue;

                int noise = mix(x, z, seed);
                int coverage = 42 + Math.floorMod(noise, 35);
                if (Math.floorMod(noise >>> 8, 100) >= coverage) continue;

                BlockPos top = surface.down();
                IBlockState existing = world.getBlockState(top);
                if (!isNaturalSurface(existing.getBlock())) continue;
                Block transition = transitionBlock(current, border);
                if (transition != null && transition != existing.getBlock()) {
                    world.setBlockState(top, transition.getDefaultState(), 2);
                }
            }
        }
    }

    /** Returns the biome belonging to the closest cardinal sample that differs. */
    private static Biome nearestBorderBiome(World world, int x, int z, Biome current) {
        for (int distance : SAMPLE_DISTANCES) {
            Biome east = world.getBiome(new BlockPos(x + distance, 64, z));
            if (east != current) return east;
            Biome west = world.getBiome(new BlockPos(x - distance, 64, z));
            if (west != current) return west;
            Biome south = world.getBiome(new BlockPos(x, 64, z + distance));
            if (south != current) return south;
            Biome north = world.getBiome(new BlockPos(x, 64, z - distance));
            if (north != current) return north;
        }
        return null;
    }

    private static boolean isNaturalSurface(Block block) {
        return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.STONE
                || block == Blocks.GRAVEL || block == Blocks.CLAY || block == Blocks.SNOW
                || block == Blocks.PACKED_ICE || block == Blocks.MYCELIUM
                || block == Blocks.SAND || block == Blocks.SANDSTONE
                || block == Blocks.COARSE_DIRT
                || block == com.darkworld.block.DarkBlocks.DEAD_SOIL
                || block == com.darkworld.block.DarkBlocks.MARSH_MUD
                || block == com.darkworld.block.DarkBlocks.ASHSTONE
                || block == com.darkworld.block.DarkBlocks.FROSTSTONE
                || block == com.darkworld.block.DarkBlocks.DARKSTONE;
    }

    private static Block transitionBlock(Biome a, Biome b) {
        if (a == DarkBiomes.BLACK_MARSH || b == DarkBiomes.BLACK_MARSH) return Blocks.CLAY;
        if (a == DarkBiomes.FROSTLANDS || b == DarkBiomes.FROSTLANDS) return Blocks.GRAVEL;
        if (a == DarkBiomes.ASHEN_WASTES || b == DarkBiomes.ASHEN_WASTES
                || a == DarkBiomes.CURSED_MOUNTAINS || b == DarkBiomes.CURSED_MOUNTAINS) {
            return Blocks.STONE;
        }
        if (a == DarkBiomes.DEAD_FOREST || b == DarkBiomes.DEAD_FOREST
                || a == DarkBiomes.ANCIENT_THICKET || b == DarkBiomes.ANCIENT_THICKET) {
            return Blocks.COARSE_DIRT;
        }
        return Blocks.GRAVEL;
    }

    private static int mix(int x, int z, long seed) {
        long value = seed ^ ((long)x * 0x9E3779B97F4A7C15L) ^ ((long)z * 0xC2B2AE3D27D4EB4FL);
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return (int)(value ^ (value >>> 32));
    }
}
