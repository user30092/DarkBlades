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
 * Creates small biome-colored cave formations in naturally enclosed stone
 * pockets. Candidate columns and all writes stay inside the generating chunk.
 */
public final class DarkCaveFormationWorldGenerator implements IWorldGenerator {
    private static final int MIN_Y = 10;
    private static final int MAX_Y = 54;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        int maxY = Math.min(MAX_Y, world.getActualHeight() - 3);
        if (maxY <= MIN_Y) return;

        for (int attempt = 0; attempt < 9; attempt++) {
            int x = chunkX * 16 + 1 + random.nextInt(14);
            int z = chunkZ * 16 + 1 + random.nextInt(14);
            int y = MIN_Y + random.nextInt(maxY - MIN_Y);
            BlockPos floor = new BlockPos(x, y, z);
            if (!world.isAirBlock(floor) || !world.isAirBlock(floor.up())) continue;

            Biome biome = world.getBiome(floor);
            Block material = formationFor(biome);
            if (material == null || !isNaturalStone(world, floor.down())) continue;

            int ceilingDistance = 2;
            while (ceilingDistance <= 8 && world.isAirBlock(floor.up(ceilingDistance))) {
                ceilingDistance++;
            }
            if (ceilingDistance < 4 || ceilingDistance > 8) continue;
            BlockPos ceiling = floor.up(ceilingDistance);
            if (!isNaturalStone(world, ceiling)) continue;
            if (world.getBiome(ceiling) != biome) continue;

            int stalagmite = Math.min(1 + random.nextInt(3), ceilingDistance - 2);
            int stalactite = Math.min(random.nextInt(3), ceilingDistance - stalagmite - 1);
            for (int i = 0; i < stalagmite; i++) {
                BlockPos target = floor.up(i);
                if (world.isAirBlock(target)) {
                    world.setBlockState(target, material.getDefaultState(), 2);
                }
            }
            for (int i = 0; i < stalactite; i++) {
                BlockPos target = ceiling.down(i + 1);
                if (world.isAirBlock(target)) {
                    world.setBlockState(target, material.getDefaultState(), 2);
                }
            }
        }
    }

    private static Block formationFor(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS || biome == DarkBiomes.DEAD_FOREST) {
            return DarkBlocks.DARKSTONE;
        }
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        if (biome == DarkBiomes.BLACK_MARSH) return Blocks.CLAY;
        return null;
    }

    private static boolean isNaturalStone(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block == Blocks.STONE || block == Blocks.GRAVEL || block == Blocks.CLAY
                || block == Blocks.PACKED_ICE || block == DarkBlocks.ASHSTONE
                || block == DarkBlocks.DARKSTONE || block == DarkBlocks.FROSTSTONE
                || block == DarkBlocks.MARSH_MUD;
    }
}
