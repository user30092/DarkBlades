package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.dimension.DarkDimensions;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Chunk-confined realm landmarks and material deposits for the first dimension pass. */
public final class DarkRealmWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || !DarkDimensions.isDarkDimension(world.provider.getDimension())) return;
        int dimension = world.provider.getDimension();
        for (int attempt = 0; attempt < 5; attempt++) {
            int x = chunkX * 16 + 2 + random.nextInt(12);
            int z = chunkZ * 16 + 2 + random.nextInt(12);
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 5 || surface.getY() > world.getActualHeight() - 12) continue;

            if (dimension == DarkDimensions.ABYSS_ID) {
                generateAbyssFeature(world, random, surface);
                generateDeposit(world, random, x, surface.getY() - 8 - random.nextInt(20), z,
                    Blocks.STONE.getDefaultState(), DarkBlocks.GLOOM_ORE.getDefaultState());
            } else if (dimension == DarkDimensions.ASHEN_ID) {
                generateAshenFeature(world, random, surface);
                generateDeposit(world, random, x, surface.getY() - 8 - random.nextInt(24), z,
                    Blocks.STONE.getDefaultState(), DarkBlocks.ASHEN_ORE.getDefaultState());
            } else {
                generateAncientFeature(world, random, surface);
                generateDeposit(world, random, x, surface.getY() - 8 - random.nextInt(22), z,
                    Blocks.STONE.getDefaultState(), DarkBlocks.FROST_CRYSTAL_ORE.getDefaultState());
            }
        }
    }

    private static void generateAbyssFeature(World world, Random random, BlockPos surface) {
        int height = 3 + random.nextInt(7);
        for (int y = 0; y < height; y++) {
            BlockPos pos = surface.up(y);
            if (!world.isAirBlock(pos)) break;
            world.setBlockState(pos, DarkBlocks.CORRUPTED_STONE.getDefaultState(), 2);
        }
        if (random.nextInt(3) == 0) {
            BlockPos crown = surface.up(height);
            if (world.isAirBlock(crown)) world.setBlockState(crown, DarkBlocks.GLOOM_ORE.getDefaultState(), 2);
        }
    }

    private static void generateAshenFeature(World world, Random random, BlockPos surface) {
        int radius = 1 + random.nextInt(2);
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (dx * dx + dz * dz > radius * radius + 1) continue;
            BlockPos pos = surface.down().add(dx, 0, dz);
            if (world.getBlockState(pos).getBlock() == Blocks.STONE)
                world.setBlockState(pos, DarkBlocks.ASHSTONE.getDefaultState(), 2);
        }
        if (random.nextInt(4) == 0) {
            BlockPos vent = surface.up();
            if (world.isAirBlock(vent)) world.setBlockState(vent, Blocks.FIRE.getDefaultState(), 2);
        }
    }

    private static void generateAncientFeature(World world, Random random, BlockPos surface) {
        int height = 2 + random.nextInt(4);
        for (int y = 0; y < height; y++) {
            BlockPos pos = surface.up(y);
            if (!world.isAirBlock(pos)) break;
            world.setBlockState(pos, DarkBlocks.ANCIENT_STONE.getDefaultState(), 2);
        }
        if (random.nextBoolean()) {
            BlockPos cap = surface.up(height);
            if (world.isAirBlock(cap)) world.setBlockState(cap, DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState(), 2);
        }
    }

    private static void generateDeposit(World world, Random random, int x, int y, int z,
                                        IBlockState host, IBlockState ore) {
        if (y < 4 || y >= world.getActualHeight() - 2) return;
        int size = 3 + random.nextInt(5);
        for (int i = 0; i < size; i++) {
            int dx = random.nextInt(5) - 2, dy = random.nextInt(3) - 1, dz = random.nextInt(5) - 2;
            BlockPos pos = new BlockPos(x + dx, y + dy, z + dz);
            if ((pos.getX() >> 4) != (x >> 4) || (pos.getZ() >> 4) != (z >> 4)) continue;
            if (world.getBlockState(pos).getBlock() == host.getBlock()) world.setBlockState(pos, ore, 2);
        }
    }
}
