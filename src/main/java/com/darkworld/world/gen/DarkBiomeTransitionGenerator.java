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

/**
 * Adds a narrow, deterministic surface transition where two regional biomes
 * meet. It only changes the exposed top block in the current chunk; it never
 * edits terrain below the surface or writes into neighboring chunks.
 */
public final class DarkBiomeTransitionGenerator implements IWorldGenerator {
    private static final int SAMPLE_DISTANCE = 24;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;
        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                int x = baseX + localX;
                int z = baseZ + localZ;
                BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
                if (surface.getY() < 2) continue;

                Biome current = world.getBiome(surface);
                Biome neighbor = borderingBiome(world, x, z, current);
                if (neighbor == null) continue;

                int edgeNoise = mix(x, z, world.getSeed());
                // Irregular coverage prevents a perfectly straight artificial seam.
                int coverage = 42 + Math.floorMod(edgeNoise, 35);
                int distance = nearestDifferentSampleDistance(world, x, z, current);
                if (distance > 16 || Math.floorMod(edgeNoise >>> 8, 100) >= coverage) continue;

                BlockPos top = surface.down();
                IBlockState existing = world.getBlockState(top);
                if (!isNaturalSurface(existing.getBlock())) continue;

                Block transition = transitionBlock(current, neighbor);
                if (transition != null && transition != existing.getBlock()) {
                    world.setBlockState(top, transition.getDefaultState(), 2);
                }
            }
        }
    }

    private static Biome borderingBiome(World world, int x, int z, Biome current) {
        int[][] offsets = {{SAMPLE_DISTANCE, 0}, {-SAMPLE_DISTANCE, 0},
                           {0, SAMPLE_DISTANCE}, {0, -SAMPLE_DISTANCE}};
        for (int[] offset : offsets) {
            Biome candidate = world.getBiome(new BlockPos(x + offset[0], 64, z + offset[1]));
            if (candidate != current) return candidate;
        }
        return null;
    }

    private static int nearestDifferentSampleDistance(World world, int x, int z, Biome current) {
        int nearest = Integer.MAX_VALUE;
        for (int distance = 4; distance <= SAMPLE_DISTANCE; distance += 4) {
            if (world.getBiome(new BlockPos(x + distance, 64, z)) != current
                    || world.getBiome(new BlockPos(x - distance, 64, z)) != current
                    || world.getBiome(new BlockPos(x, 64, z + distance)) != current
                    || world.getBiome(new BlockPos(x, 64, z - distance)) != current) {
                nearest = distance;
                break;
            }
        }
        return nearest;
    }

    private static boolean isNaturalSurface(Block block) {
        return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.STONE
                || block == Blocks.GRAVEL || block == Blocks.CLAY || block == Blocks.SNOW
                || block == Blocks.PACKED_ICE || block == Blocks.MYCELIUM
                || block == Blocks.SAND || block == Blocks.SANDSTONE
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
        long value = seed ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL);
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return (int) (value ^ (value >>> 32));
    }
}
