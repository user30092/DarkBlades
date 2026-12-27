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

/** Builds biome-specific deterministic surface caps and shallow filler layers. */
public final class DarkSurfaceStrataGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        long seed = world.getSeed();
        for (int dz = 0; dz < 16; dz++) for (int dx = 0; dx < 16; dx++) {
            int x = chunkX * 16 + dx, z = chunkZ * 16 + dz;
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 5 || surface.getY() >= world.getActualHeight()) continue;
            Biome biome = world.getBiome(surface);
            Block cap = capFor(biome), filler = fillerFor(biome);
            if (cap == null || filler == null) continue;
            BlockPos top = surface.down();
            if (!isReplaceableTerrain(world.getBlockState(top).getBlock(), biome)) continue;
            world.setBlockState(top, cap.getDefaultState(), 2);
            int depth = 2 + (int)Math.floorMod(mix(seed, x, z), 4L);
            for (int layer = 1; layer <= depth; layer++) {
                BlockPos below = top.down(layer);
                Block current = world.getBlockState(below).getBlock();
                if (current == Blocks.STONE || current == Blocks.DIRT || current == Blocks.GRASS
                        || current == Blocks.GRAVEL || current == Blocks.CLAY || current == Blocks.SAND
                        || current == Blocks.SANDSTONE || current == Blocks.PACKED_ICE || current == Blocks.SNOW
                        || current == DarkBlocks.DEAD_SOIL || current == DarkBlocks.MARSH_MUD
                        || current == DarkBlocks.ROOTBOUND_SOIL || current == DarkBlocks.ASHSTONE
                        || current == DarkBlocks.FROSTSTONE || current == DarkBlocks.DARKSTONE
                        || current == DarkBlocks.MARSHSTONE) {
                    world.setBlockState(below, filler.getDefaultState(), 2);
                } else break;
            }
        }
    }

    private static Block capFor(Biome biome) {
        if (biome == DarkBiomes.DEAD_FOREST) return DarkBlocks.DEAD_SOIL;
        if (biome == DarkBiomes.ANCIENT_THICKET) return DarkBlocks.ROOTBOUND_SOIL;
        if (biome == DarkBiomes.BLACK_MARSH) return DarkBlocks.MARSH_MUD;
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return DarkBlocks.DARKSTONE;
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        return null;
    }

    private static Block fillerFor(Biome biome) {
        if (biome == DarkBiomes.DEAD_FOREST) return DarkBlocks.DEAD_SOIL;
        if (biome == DarkBiomes.ANCIENT_THICKET) return DarkBlocks.ROOTBOUND_SOIL;
        if (biome == DarkBiomes.BLACK_MARSH) return DarkBlocks.MARSHSTONE;
        if (biome == DarkBiomes.ASHEN_WASTES) return DarkBlocks.ASHSTONE;
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return DarkBlocks.DARKSTONE;
        if (biome == DarkBiomes.FROSTLANDS) return DarkBlocks.FROSTSTONE;
        return Blocks.DIRT;
    }

    private static boolean isReplaceableTerrain(Block block, Biome biome) {
        if (biome == DarkBiomes.FORGOTTEN_PLAINS) return false;
        return block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.STONE
                || block == Blocks.GRAVEL || block == Blocks.CLAY || block == Blocks.SNOW
                || block == Blocks.PACKED_ICE || block == Blocks.SAND || block == Blocks.SANDSTONE
                || block == DarkBlocks.DEAD_SOIL || block == DarkBlocks.MARSH_MUD
                || block == DarkBlocks.ROOTBOUND_SOIL || block == DarkBlocks.ASHSTONE
                || block == DarkBlocks.FROSTSTONE || block == DarkBlocks.DARKSTONE
                || block == DarkBlocks.MARSHSTONE;
    }

    private static long mix(long seed, int x, int z) {
        long value = seed ^ ((long)x * 0x9E3779B97F4A7C15L) ^ ((long)z * 0xC2B2AE3D27D4EB4FL);
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
