package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IWorldGenerator;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;

/** Biome-specific undergrowth pass. All attempts are confined to the owning chunk. */
public final class DarkVegetationWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        for (int i = 0; i < 28; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 2) continue;
            Biome biome = world.getBiome(surface);
            BlockPos ground = surface.down();
            Block groundBlock = world.getBlockState(ground).getBlock();
            if (!world.isAirBlock(surface)) continue;

            if (biome == DarkBiomes.DEAD_FOREST) {
                if (random.nextInt(100) < 48) place(world, surface, ground, Blocks.DEADBUSH, groundBlock);
                else if (random.nextInt(100) < 12) placeMushroom(world, surface, ground, groundBlock, random);
            } else if (biome == DarkBiomes.BLACK_MARSH) {
                if (random.nextInt(100) < 38) placeMushroom(world, surface, ground, groundBlock, random);
                else placeReeds(world, surface, ground, random);
            } else if (biome == DarkBiomes.ASHEN_WASTES) {
                if (random.nextInt(100) < 32) place(world, surface, ground, Blocks.DEADBUSH, groundBlock);
            } else if (biome == DarkBiomes.FORGOTTEN_PLAINS) {
                if (random.nextInt(100) < 68) place(world, surface, ground, Blocks.TALLGRASS, groundBlock);
                else if (random.nextInt(100) < 9) placeFlower(world, surface, ground, groundBlock, random);
            } else if (biome == DarkBiomes.CURSED_MOUNTAINS) {
                if (random.nextInt(100) < 16) place(world, surface, ground, Blocks.DEADBUSH, groundBlock);
            } else if (biome == DarkBiomes.FROSTLANDS) {
                if (random.nextInt(100) < 22 && groundBlock == com.darkworld.block.DarkBlocks.FROSTSTONE) {
                    world.setBlockState(surface, Blocks.SNOW_LAYER.getDefaultState(), 2);
                }
            } else if (biome == DarkBiomes.ANCIENT_THICKET) {
                if (random.nextInt(100) < 58) place(world, surface, ground, Blocks.TALLGRASS, groundBlock);
                else if (random.nextInt(100) < 18) placeMushroom(world, surface, ground, groundBlock, random);
            }
        }
    }

    private static void place(World world, BlockPos pos, BlockPos ground, Block block, Block support) {
        if (support == Blocks.GRASS || support == Blocks.DIRT || support == Blocks.MYCELIUM
                || support == com.darkworld.block.DarkBlocks.DEAD_SOIL
                || support == com.darkworld.block.DarkBlocks.MARSH_MUD
                || support == com.darkworld.block.DarkBlocks.ASHSTONE
                || support == com.darkworld.block.DarkBlocks.DARKSTONE) {
            if (block.canPlaceBlockAt(world, pos)) world.setBlockState(pos, block.getDefaultState(), 2);
        }
    }

    private static void placeMushroom(World world, BlockPos pos, BlockPos ground, Block support, Random random) {
        if (support != Blocks.GRASS && support != Blocks.DIRT && support != Blocks.MYCELIUM
                && support != com.darkworld.block.DarkBlocks.DEAD_SOIL
                && support != com.darkworld.block.DarkBlocks.MARSH_MUD) return;
        Block mushroom = random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM;
        if (mushroom.canBlockStay(world, pos, mushroom.getDefaultState()))
            world.setBlockState(pos, mushroom.getDefaultState(), 2);
    }

    private static void placeFlower(World world, BlockPos pos, BlockPos ground, Block support, Random random) {
        if (support != Blocks.GRASS && support != Blocks.DIRT) return;
        Block flower = random.nextBoolean() ? Blocks.YELLOW_FLOWER : Blocks.RED_FLOWER;
        if (flower.canPlaceBlockAt(world, pos)) world.setBlockState(pos, flower.getDefaultState(), 2);
    }

    private static void placeReeds(World world, BlockPos pos, BlockPos ground, Random random) {
        if (random.nextInt(100) >= 24) return;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            Material material = world.getBlockState(ground.add(dx, 0, dz)).getMaterial();
            if (material == Material.WATER && Blocks.REEDS.canPlaceBlockAt(world, pos)) {
                world.setBlockState(pos, Blocks.REEDS.getDefaultState(), 2);
                return;
            }
        }
    }
}
