package com.darkworld.world.gen;

import java.util.Random;

import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Seeded shallow cave geology that reinforces the surface biome palette underground. */
public final class DarkCaveGeologyGenerator implements IWorldGenerator {
    private static final int MIN_Y = 8;
    private static final int MAX_Y = 52;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        int heightLimit = Math.min(MAX_Y, world.getActualHeight() - 8);
        if (heightLimit <= MIN_Y) return;

        for (int vein = 0; vein < 7; vein++) {
            int x = chunkX * 16 + 1 + random.nextInt(14);
            int z = chunkZ * 16 + 1 + random.nextInt(14);
            int y = MIN_Y + random.nextInt(heightLimit - MIN_Y);
            BlockPos center = new BlockPos(x, y, z);
            Biome biome = world.getBiome(center);
            Block material = geologyFor(biome);
            if (material == null || world.getBlockState(center).getBlock() != Blocks.STONE) continue;

            int radius = 1 + random.nextInt(2);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (dx * dx + dy * dy + dz * dz > radius * radius + random.nextInt(2)) continue;
                        BlockPos target = center.add(dx, dy, dz);
                        if (target.getY() < MIN_Y || target.getY() >= heightLimit) continue;
                        if (world.getBlockState(target).getBlock() == Blocks.STONE
                                && world.getBiome(target) == biome) {
                            world.setBlockState(target, material.getDefaultState(), 2);
                        }
                    }
                }
            }
        }
    }

    private static Block geologyFor(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS || biome == DarkBiomes.DEAD_FOREST) {
            return DarkBlocks.DARKSTONE;
        }
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        if (biome == DarkBiomes.BLACK_MARSH) return Blocks.CLAY;
        return null;
    }
}
