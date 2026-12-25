package com.darkworld.world.gen;

import java.util.Random;

import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/**
 * Adds small, irregular surface-ground patches that break up otherwise uniform
 * biome floors. Every patch is kept inside its source chunk and only replaces
 * known natural surface materials.
 */
public final class DarkGroundCoverWorldGenerator implements IWorldGenerator {
    private static final IBlockState PODZOL = Blocks.DIRT.getStateFromMeta(2);
    private static final IBlockState COARSE_DIRT = Blocks.DIRT.getStateFromMeta(1);
    private static final IBlockState MYCELIUM = Blocks.MYCELIUM.getDefaultState();
    private static final IBlockState GRAVEL = Blocks.GRAVEL.getDefaultState();
    private static final IBlockState CLAY = Blocks.CLAY.getDefaultState();
    private static final IBlockState SNOW = Blocks.SNOW_LAYER.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        for (int attempt = 0; attempt < 7; attempt++) {
            // Radius is at most two, so this margin keeps the full patch local.
            int centerX = chunkX * 16 + 2 + random.nextInt(12);
            int centerZ = chunkZ * 16 + 2 + random.nextInt(12);
            BlockPos centerSurface = world.getHeight(new BlockPos(centerX, 0, centerZ));
            if (centerSurface.getY() < 2) continue;

            Biome biome = world.getBiome(centerSurface);
            IBlockState patch = materialFor(biome);
            if (patch == null) continue;

            int radius = 1 + random.nextInt(2);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + random.nextInt(2)) continue;
                    int x = centerX + dx;
                    int z = centerZ + dz;
                    if ((x >> 4) != chunkX || (z >> 4) != chunkZ) continue;

                    BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
                    if (surface.getY() < 2 || world.getBiome(surface) != biome) continue;
                    BlockPos ground = surface.down();
                    IBlockState old = world.getBlockState(ground);
                    if (!isNaturalSurface(old)) continue;

                    if (patch == SNOW) {
                        if (world.isAirBlock(surface) && Blocks.SNOW_LAYER.canPlaceBlockAt(world, surface)) {
                            world.setBlockState(surface, SNOW, 2);
                        }
                    } else {
                        world.setBlockState(ground, patch, 2);
                    }
                }
            }
        }
    }

    private static IBlockState materialFor(Biome biome) {
        if (biome == DarkBiomes.DEAD_FOREST) return PODZOL;
        if (biome == DarkBiomes.BLACK_MARSH) return CLAY;
        if (biome == DarkBiomes.ASHEN_WASTES) return GRAVEL;
        if (biome == DarkBiomes.FORGOTTEN_PLAINS) return COARSE_DIRT;
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return GRAVEL;
        if (biome == DarkBiomes.FROSTLANDS) return SNOW;
        if (biome == DarkBiomes.ANCIENT_THICKET) return randomThicketMaterial();
        return null;
    }

    private static IBlockState randomThicketMaterial() {
        // Alternating soil textures keep the floor varied without adding blocks.
        return (System.nanoTime() & 1L) == 0L ? PODZOL : MYCELIUM;
    }

    private static boolean isNaturalSurface(IBlockState state) {
        return state.getBlock() == Blocks.GRASS
                || state.getBlock() == Blocks.DIRT
                || state.getBlock() == Blocks.MYCELIUM
                || state.getBlock() == DarkBlocks.DEAD_SOIL
                || state.getBlock() == DarkBlocks.MARSH_MUD
                || state.getBlock() == DarkBlocks.ASHSTONE
                || state.getBlock() == DarkBlocks.DARKSTONE
                || state.getBlock() == DarkBlocks.FROSTSTONE;
    }
}
