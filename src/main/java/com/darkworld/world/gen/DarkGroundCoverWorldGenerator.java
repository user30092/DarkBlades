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

/** Seeded, chunk-contained surface patches made from the authored regional palette. */
public final class DarkGroundCoverWorldGenerator implements IWorldGenerator {
    private static final IBlockState SNOW = Blocks.SNOW_LAYER.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        for (int attempt = 0; attempt < 7; attempt++) {
            int centerX = chunkX * 16 + 2 + random.nextInt(12);
            int centerZ = chunkZ * 16 + 2 + random.nextInt(12);
            BlockPos centerSurface = world.getHeight(new BlockPos(centerX, 0, centerZ));
            if (centerSurface.getY() < 2) continue;
            Biome biome = world.getBiome(centerSurface);
            IBlockState patch = materialFor(biome, random);
            if (patch == null) continue;
            int radius = 1 + random.nextInt(2);
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + random.nextInt(2)) continue;
                    int x = centerX + dx, z = centerZ + dz;
                    if ((x >> 4) != chunkX || (z >> 4) != chunkZ) continue;
                    BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
                    if (surface.getY() < 2 || world.getBiome(surface) != biome) continue;
                    BlockPos ground = surface.down();
                    if (!isNaturalSurface(world.getBlockState(ground))) continue;
                    if (patch == SNOW) {
                        if (world.isAirBlock(surface) && Blocks.SNOW_LAYER.canPlaceBlockAt(world, surface))
                            world.setBlockState(surface, SNOW, 2);
                    } else {
                        world.setBlockState(ground, patch, 2);
                    }
                }
            }
        }
    }

    private static IBlockState materialFor(Biome biome, Random random) {
        if (biome == DarkBiomes.DEAD_FOREST) return DarkBlocks.DEAD_SOIL.getDefaultState();
        if (biome == DarkBiomes.BLACK_MARSH) return DarkBlocks.MARSH_MUD.getDefaultState();
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE.getDefaultState();
        if (biome == DarkBiomes.FORGOTTEN_PLAINS) return DarkBlocks.ROOTBOUND_SOIL.getDefaultState();
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return DarkBlocks.CORRUPTED_STONE.getDefaultState();
        if (biome == DarkBiomes.FROSTLANDS) return SNOW;
        if (biome == DarkBiomes.ANCIENT_THICKET)
            return random.nextBoolean() ? DarkBlocks.ROOTBOUND_SOIL.getDefaultState()
                    : DarkBlocks.DEAD_SOIL.getDefaultState();
        return null;
    }

    private static boolean isNaturalSurface(IBlockState state) {
        return state.getBlock() == DarkBlocks.DEAD_SOIL || state.getBlock() == DarkBlocks.MARSH_MUD
                || state.getBlock() == DarkBlocks.ROOTBOUND_SOIL || state.getBlock() == DarkBlocks.ASHSTONE
                || state.getBlock() == DarkBlocks.DARKSTONE || state.getBlock() == DarkBlocks.CORRUPTED_STONE
                || state.getBlock() == DarkBlocks.FROSTSTONE || state.getBlock() == DarkBlocks.MARSHSTONE;
    }
}
