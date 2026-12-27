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

/** Biome-colored stalagmites and stalactites in naturally enclosed cave pockets. */
public final class DarkCaveFormationWorldGenerator implements IWorldGenerator {
    private static final int MIN_Y = 10, MAX_Y = 54;
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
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
            int distance = 2;
            while (distance <= 8 && world.isAirBlock(floor.up(distance))) distance++;
            if (distance < 4 || distance > 8) continue;
            BlockPos ceiling = floor.up(distance);
            if (!isNaturalStone(world, ceiling) || world.getBiome(ceiling) != biome) continue;
            int stalagmite = Math.min(1 + random.nextInt(3), distance - 2);
            int stalactite = Math.min(random.nextInt(3), distance - stalagmite - 1);
            for (int i = 0; i < stalagmite; i++) {
                BlockPos target = floor.up(i);
                if (world.isAirBlock(target)) world.setBlockState(target, material.getDefaultState(), 2);
            }
            for (int i = 0; i < stalactite; i++) {
                BlockPos target = ceiling.down(i + 1);
                if (world.isAirBlock(target)) world.setBlockState(target, material.getDefaultState(), 2);
            }
        }
    }
    private static Block formationFor(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS || biome == DarkBiomes.DEAD_FOREST
                || biome == DarkBiomes.FORGOTTEN_PLAINS) return DarkBlocks.DARKSTONE;
        if (biome == DarkBiomes.ANCIENT_THICKET) return DarkBlocks.ANCIENT_STONE;
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        if (biome == DarkBiomes.BLACK_MARSH) return DarkBlocks.MARSHSTONE;
        return null;
    }
    private static boolean isNaturalStone(World world, BlockPos pos) {
        Block block = world.getBlockState(pos).getBlock();
        return block == Blocks.STONE || block == Blocks.GRAVEL || block == Blocks.CLAY
                || block == Blocks.PACKED_ICE || block == DarkBlocks.ASHSTONE || block == DarkBlocks.DARKSTONE
                || block == DarkBlocks.FROSTSTONE || block == DarkBlocks.MARSHSTONE
                || block == DarkBlocks.MARSH_MUD || block == DarkBlocks.CORRUPTED_STONE
                || block == DarkBlocks.ANCIENT_STONE;
    }
}
