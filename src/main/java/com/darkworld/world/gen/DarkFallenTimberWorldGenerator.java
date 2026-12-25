package com.darkworld.world.gen;

import java.util.Random;

import com.darkworld.world.biome.DarkBiomes;

import net.minecraft.block.BlockLog;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/**
 * Adds occasional fallen timber to old-growth regions.
 * Every candidate and every block it writes remains inside the owning chunk.
 */
public final class DarkFallenTimberWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        for (int attempt = 0; attempt < 2; attempt++) {
            int x = chunkX * 16 + 3 + random.nextInt(10);
            int z = chunkZ * 16 + 3 + random.nextInt(10);
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 2 || surface.getY() >= world.getActualHeight() - 2) continue;

            Biome biome = world.getBiome(surface);
            int chance;
            if (biome == DarkBiomes.DEAD_FOREST) chance = 42;
            else if (biome == DarkBiomes.ANCIENT_THICKET) chance = 22;
            else if (biome == DarkBiomes.BLACK_MARSH) chance = 12;
            else continue;
            if (random.nextInt(100) >= chance) continue;

            int length = 2 + random.nextInt(3);
            boolean alongX = random.nextBoolean();
            int direction = random.nextBoolean() ? 1 : -1;
            int startX = x;
            int startZ = z;
            if (alongX) {
                startX = direction > 0
                        ? chunkX * 16 + 2 + random.nextInt(13 - length)
                        : chunkX * 16 + 2 + length + random.nextInt(13 - length);
            } else {
                startZ = direction > 0
                        ? chunkZ * 16 + 2 + random.nextInt(13 - length)
                        : chunkZ * 16 + 2 + length + random.nextInt(13 - length);
            }

            BlockPos start = new BlockPos(startX, surface.getY(), startZ);
            if (!validGround(world, start.down(), biome)) continue;
            IBlockState log = Blocks.LOG.getDefaultState().withProperty(BlockLog.LOG_AXIS,
                    alongX ? BlockLog.EnumAxis.X : BlockLog.EnumAxis.Z);

            boolean clear = true;
            for (int i = 0; i < length; i++) {
                BlockPos target = start.add(alongX ? direction * i : 0, 0,
                        alongX ? 0 : direction * i);
                if (!world.isAirBlock(target) || world.getBiome(target) != biome) {
                    clear = false;
                    break;
                }
            }
            if (!clear) continue;

            for (int i = 0; i < length; i++) {
                BlockPos target = start.add(alongX ? direction * i : 0, 0,
                        alongX ? 0 : direction * i);
                world.setBlockState(target, log, 2);
            }
            // A broken-off branch is represented by a short upright stump.
            if (random.nextInt(3) == 0) {
                BlockPos stump = start.add(alongX ? -direction : 0, 0, alongX ? 0 : -direction);
                if (stump.getX() >= chunkX * 16 && stump.getX() < chunkX * 16 + 16
                        && stump.getZ() >= chunkZ * 16 && stump.getZ() < chunkZ * 16 + 16
                        && world.isAirBlock(stump) && world.isAirBlock(stump.up())) {
                    world.setBlockState(stump, Blocks.LOG.getDefaultState(), 2);
                    world.setBlockState(stump.up(), Blocks.LOG.getDefaultState(), 2);
                }
            }
        }
    }

    private static boolean validGround(World world, BlockPos ground, Biome biome) {
        if (world.getBiome(ground) != biome) return false;
        net.minecraft.block.Block block = world.getBlockState(ground).getBlock();
        return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.MYCELIUM
                || block == com.darkworld.block.DarkBlocks.DEAD_SOIL
                || block == com.darkworld.block.DarkBlocks.MARSH_MUD;
    }
}
