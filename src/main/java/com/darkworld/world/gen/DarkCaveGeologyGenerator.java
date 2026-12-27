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

/**
 * Regional underground geology and ore veins.
 *
 * The ore pass deliberately recognizes both vanilla stone (the generator's
 * initial host) and DarkBlades' own regional stone. This keeps ore generation
 * independent of Forge world-generator ordering.
 */
public final class DarkCaveGeologyGenerator implements IWorldGenerator {
    private static final int MIN_Y = 8;
    private static final int MAX_Y = 52;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        int heightLimit = Math.min(MAX_Y, world.getActualHeight() - 8);
        if (heightLimit <= MIN_Y + 1) return;

        generateRegionalStone(random, chunkX, chunkZ, world, heightLimit);
        generateRegionalOres(random, chunkX, chunkZ, world, heightLimit);
    }

    private static void generateRegionalStone(Random random, int chunkX, int chunkZ,
                                              World world, int heightLimit) {
        for (int attempt = 0; attempt < 7; attempt++) {
            BlockPos center = randomPosition(random, chunkX, chunkZ,
                    MIN_Y, heightLimit);
            Biome biome = world.getBiome(center);
            Block regionalStone = geologyFor(biome);
            if (regionalStone != null && world.getBlockState(center).getBlock() == Blocks.STONE) {
                replaceHostRock(world, random, chunkX, chunkZ, center,
                        regionalStone, 1 + random.nextInt(2), biome);
            }
        }
    }

    private static void generateRegionalOres(Random random, int chunkX, int chunkZ,
                                             World world, int heightLimit) {
        int upper = Math.min(38, heightLimit - 1);
        int lower = Math.min(10, upper);
        if (upper < MIN_Y) return;

        // Multiple small veins are preferable to isolated single ore blocks.
        for (int attempt = 0; attempt < 5; attempt++) {
            int y = lower + random.nextInt(Math.max(1, upper - lower + 1));
            BlockPos center = randomPosition(random, chunkX, chunkZ, y, y + 1);
            Biome biome = world.getBiome(center);
            Block ore = oreFor(biome, y, random);
            if (ore == null || !isRegionalHost(world.getBlockState(center).getBlock())) continue;

            int radius = 1 + random.nextInt(2);
            replaceHostRock(world, random, chunkX, chunkZ, center, ore, radius, biome);
        }
    }

    private static BlockPos randomPosition(Random random, int chunkX, int chunkZ,
                                           int minY, int maxYExclusive) {
        int range = Math.max(1, maxYExclusive - minY);
        return new BlockPos(chunkX * 16 + 1 + random.nextInt(14),
                minY + random.nextInt(range),
                chunkZ * 16 + 1 + random.nextInt(14));
    }

    private static void replaceHostRock(World world, Random random, int chunkX, int chunkZ,
                                        BlockPos center, Block replacement, int radius,
                                        Biome sourceBiome) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dy * dy + dz * dz > radius * radius + 1) continue;
                    BlockPos target = center.add(dx, dy, dz);
                    if ((target.getX() >> 4) != chunkX || (target.getZ() >> 4) != chunkZ) continue;
                    if (target.getY() < MIN_Y || target.getY() >= world.getActualHeight() - 1) continue;
                    if (world.getBiome(target) != sourceBiome) continue;
                    Block host = world.getBlockState(target).getBlock();
                    if (replacement == host || !isRegionalHost(host)) continue;
                    world.setBlockState(target, replacement.getDefaultState(), 2);
                }
            }
        }
    }

    private static boolean isRegionalHost(Block block) {
        return block == Blocks.STONE
                || block == DarkBlocks.ASHSTONE
                || block == DarkBlocks.DARKSTONE
                || block == DarkBlocks.FROSTSTONE
                || block == DarkBlocks.MARSHSTONE
                || block == DarkBlocks.CORRUPTED_STONE;
    }

    private static Block geologyFor(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS || biome == DarkBiomes.DEAD_FOREST)
            return DarkBlocks.DARKSTONE;
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        if (biome == DarkBiomes.BLACK_MARSH) return DarkBlocks.MARSHSTONE;
        return null;
    }

    private static Block oreFor(Biome biome, int y, Random random) {
        if (biome == DarkBiomes.ASHEN_WASTES && y >= 12 && y <= 48
                && random.nextInt(100) < 65) return DarkBlocks.ASHEN_ORE;
        if (biome == DarkBiomes.FROSTLANDS && y >= 10 && y <= 34
                && random.nextInt(100) < 55) return DarkBlocks.FROST_CRYSTAL_ORE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS && y >= 8 && y <= 24
                && random.nextInt(100) < 35) return DarkBlocks.GLOOM_ORE;
        return null;
    }
}
