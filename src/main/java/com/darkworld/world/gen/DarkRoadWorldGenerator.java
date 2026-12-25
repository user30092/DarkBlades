package com.darkworld.world.gen;

import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.Random;

/**
 * Seed-aligned road grid. Absolute world coordinates keep routes continuous
 * across chunk borders; roads are only surfaced where the biome is plains.
 */
public final class DarkRoadWorldGenerator implements IWorldGenerator {
    private static final int ROUTE_SPACING = 96;
    private static final int ROUTE_WIDTH = 3;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        int xOffset = (int) Math.floorMod(world.getSeed() ^ 0x4F1BBCDCBFA54001L, (long) ROUTE_SPACING);
        int zOffset = (int) Math.floorMod(world.getSeed() ^ 0x6A09E667F3BCC909L, (long) ROUTE_SPACING);
        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;

        for (int localZ = 0; localZ < 16; localZ++) {
            for (int localX = 0; localX < 16; localX++) {
                int x = baseX + localX;
                int z = baseZ + localZ;
                boolean eastWest = Math.floorMod(z - zOffset, ROUTE_SPACING) < ROUTE_WIDTH;
                boolean northSouth = Math.floorMod(x - xOffset, ROUTE_SPACING) < ROUTE_WIDTH;
                if (!eastWest && !northSouth) continue;

                BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
                if (world.getBiome(surface) != DarkBiomes.FORGOTTEN_PLAINS) continue;

                BlockPos ground = surface.down();
                Block block = world.getBlockState(ground).getBlock();
                if (block == Blocks.GRASS || block == Blocks.DIRT || block == Blocks.COARSE_DIRT) {
                    world.setBlockState(ground, Blocks.GRAVEL.getDefaultState(), 2);
                }
            }
        }
    }
}
