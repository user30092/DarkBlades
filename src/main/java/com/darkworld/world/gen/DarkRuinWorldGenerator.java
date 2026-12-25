package com.darkworld.world.gen;

import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import com.darkworld.world.biome.DarkBiomes;

/**
 * Small, biome-gated ruins. The complete footprint is validated before any
 * blocks are placed, preventing partial structures and cross-chunk writes.
 */
public final class DarkRuinWorldGenerator implements IWorldGenerator {
    private static final IBlockState FLOOR = Blocks.STONEBRICK.getDefaultState();
    private static final IBlockState WALL = Blocks.MOSSY_COBBLESTONE.getDefaultState();
    private static final IBlockState PILLAR = Blocks.COBBLESTONE.getDefaultState();
    private static final IBlockState ALTAR = Blocks.CHISELED_STONEBRICK.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        int x = chunkX * 16 + 8 + random.nextInt(16);
        int z = chunkZ * 16 + 8 + random.nextInt(16);
        BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
        Biome biome = world.getBiome(surface);

        boolean eligible = biome == DarkBiomes.DEAD_FOREST
            || biome == DarkBiomes.FORGOTTEN_PLAINS
            || biome == DarkBiomes.ANCIENT_THICKET;
        if (!eligible || random.nextInt(100) >= 9) return;

        int radius = 3;
        int baseY = surface.getY();
        if (baseY < 2 || baseY > world.getActualHeight() - 8) return;

        // Validate the full 7x7 footprint before modifying the world.
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                BlockPos column = new BlockPos(x + dx, 0, z + dz);
                BlockPos top = world.getHeight(column);
                if (Math.abs(top.getY() - baseY) > 1 || world.getBiome(top) != biome) return;
                IBlockState ground = world.getBlockState(top.down());
                if (ground.getBlock() != Blocks.GRASS && ground.getBlock() != Blocks.DIRT
                        && ground.getBlock() != Blocks.STONE) return;
                for (int dy = 0; dy < 5; dy++) {
                    if (!world.isAirBlock(top.up(dy))) return;
                }
            }
        }

        // A broken stone floor with a small central marker.
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (random.nextInt(100) < 82) {
                    world.setBlockState(new BlockPos(x + dx, baseY - 1, z + dz), FLOOR, 2);
                }
            }
        }
        world.setBlockState(new BlockPos(x, baseY, z), ALTAR, 2);

        // Four uneven corner pillars and discontinuous low walls.
        for (int cornerX : new int[] {-radius, radius}) {
            for (int cornerZ : new int[] {-radius, radius}) {
                int height = 2 + random.nextInt(3);
                for (int dy = 0; dy < height; dy++) {
                    world.setBlockState(new BlockPos(x + cornerX, baseY + dy, z + cornerZ), PILLAR, 2);
                }
            }
        }

        for (int side = -radius + 1; side < radius; side++) {
            if (random.nextInt(100) < 24) continue;
            placeWall(world, x + side, baseY, z - radius, random);
            placeWall(world, x + side, baseY, z + radius, random);
            if (random.nextBoolean()) placeWall(world, x - radius, baseY, z + side, random);
            if (random.nextBoolean()) placeWall(world, x + radius, baseY, z + side, random);
        }
    }

    private static void placeWall(World world, int x, int y, int z, Random random) {
        int height = random.nextInt(3);
        for (int dy = 0; dy <= height; dy++) {
            world.setBlockState(new BlockPos(x, y + dy, z), WALL, 2);
        }
    }
}
