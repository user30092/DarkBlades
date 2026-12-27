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
 * Replaces the vanilla stone substrate throughout DarkBlades regions, then
 * embeds biome-specific ore veins into the resulting authored host rock.
 */
public final class DarkCaveGeologyGenerator implements IWorldGenerator {
    private static final int MIN_STONE_Y = 1;
    private static final int MIN_ORE_Y = 8;
    private static final int MAX_ORE_Y = 48;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        replaceRegionalSubstrate(chunkX, chunkZ, world);
        generateRegionalOres(random, chunkX, chunkZ, world);
    }

    private static void replaceRegionalSubstrate(int chunkX, int chunkZ, World world) {
        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                int x = (chunkX << 4) + localX;
                int z = (chunkZ << 4) + localZ;
                BlockPos column = new BlockPos(x, 0, z);
                Biome biome = world.getBiome(column);
                Block regionalRock = geologyFor(biome);
                if (regionalRock == null) continue;

                // Leave the biome's authored surface cap and filler layers intact.
                int surfaceY = Math.min(world.getActualHeight() - 2,
                        world.getHeight(column).getY() - 6);
                for (int y = MIN_STONE_Y; y <= surfaceY; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (world.getBlockState(pos).getBlock() == Blocks.STONE) {
                        world.setBlockState(pos, regionalRock.getDefaultState(), 2);
                    }
                }
            }
        }
    }

    private static void generateRegionalOres(Random random, int chunkX, int chunkZ, World world) {
        int upper = Math.min(MAX_ORE_Y, world.getActualHeight() - 9);
        if (upper <= MIN_ORE_Y) return;

        for (int attempt = 0; attempt < 5; attempt++) {
            int y = MIN_ORE_Y + random.nextInt(upper - MIN_ORE_Y + 1);
            int x = (chunkX << 4) + 1 + random.nextInt(14);
            int z = (chunkZ << 4) + 1 + random.nextInt(14);
            BlockPos center = new BlockPos(x, y, z);
            Biome biome = world.getBiome(center);
            Block ore = oreFor(biome, y, random);
            if (ore == null || !isRegionalHost(world.getBlockState(center).getBlock())) continue;

            int radius = 1 + random.nextInt(2);
            replaceHostRock(world, random, chunkX, chunkZ, center, ore, radius, biome);
        }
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
                    if (target.getY() < MIN_ORE_Y || target.getY() >= world.getActualHeight() - 1) continue;
                    if (world.getBiome(target) != sourceBiome) continue;
                    Block host = world.getBlockState(target).getBlock();
                    if (replacement != host && isRegionalHost(host)) {
                        world.setBlockState(target, replacement.getDefaultState(), 2);
                    }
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
                || block == DarkBlocks.CORRUPTED_STONE
                || block == DarkBlocks.ANCIENT_STONE;
    }

    private static Block geologyFor(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return DarkBlocks.CORRUPTED_STONE;
        if (biome == DarkBiomes.DEAD_FOREST || biome == DarkBiomes.FORGOTTEN_PLAINS)
            return DarkBlocks.DARKSTONE;
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        if (biome == DarkBiomes.BLACK_MARSH) return DarkBlocks.MARSHSTONE;
        if (biome == DarkBiomes.ANCIENT_THICKET) return DarkBlocks.ANCIENT_STONE;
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
