package com.darkworld.world.gen;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;

/** Generates short ruined-stone crossings over existing shallow marsh channels. */
public final class DarkBridgeWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0 || random.nextInt(100) >= 18) return;
        int z = chunkZ * 16 + 4 + random.nextInt(8);
        for (int y = 48; y < 96; y++) {
            int start = -1, end = -1;
            for (int localX = 2; localX <= 13; localX++) {
                int x = chunkX * 16 + localX;
                boolean water = world.getBlockState(new BlockPos(x, y, z)).getMaterial() == Material.WATER;
                if (water) {
                    if (start < 0) start = localX;
                    end = localX;
                } else if (start >= 0) {
                    if (end - start >= 3 && start > 2 && end < 13
                            && validBanks(world, chunkX, z, y, start, end)) {
                        build(world, chunkX, z, y, start, end);
                        return;
                    }
                    start = -1;
                    end = -1;
                }
            }
            if (start >= 0 && end - start >= 3 && start > 2 && end < 13
                    && validBanks(world, chunkX, z, y, start, end)) {
                build(world, chunkX, z, y, start, end);
                return;
            }
        }
    }

    private static boolean validBanks(World world, int chunkX, int z, int y, int start, int end) {
        int left = chunkX * 16 + start - 1, right = chunkX * 16 + end + 1;
        for (int x : new int[] {left, right}) {
            BlockPos bank = new BlockPos(x, y, z);
            if (world.getBlockState(bank).getMaterial() == Material.WATER || world.isAirBlock(bank)) return false;
            if (world.getBlockState(bank.up()).getMaterial() != Material.AIR) return false;
            if (world.getBiome(bank) != DarkBiomes.BLACK_MARSH) return false;
        }
        for (int localX = start; localX <= end; localX++) {
            int x = chunkX * 16 + localX;
            BlockPos water = new BlockPos(x, y, z);
            if (world.getBlockState(water).getMaterial() != Material.WATER
                    || world.getBiome(water) != DarkBiomes.BLACK_MARSH) return false;
        }
        return true;
    }

    private static void build(World world, int chunkX, int z, int y, int start, int end) {
        for (int localX = start - 1; localX <= end + 1; localX++) {
            int x = chunkX * 16 + localX;
            world.setBlockState(new BlockPos(x, y, z), DarkBlocks.MARSHSTONE.getDefaultState(), 2);
            if (localX == start - 1 || localX == end + 1) {
                world.setBlockState(new BlockPos(x, y + 1, z), DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState(), 2);
            } else if (localX % 2 == 0) {
                world.setBlockState(new BlockPos(x, y + 1, z - 1), DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState(), 2);
                world.setBlockState(new BlockPos(x, y + 1, z + 1), DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState(), 2);
            }
        }
    }
}
