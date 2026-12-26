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

/** Chunk-confined landmarks and material deposits for the three custom realms. */
public final class DarkRealmWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || !DarkDimensions.isDarkDimension(world.provider.getDimension())) return;
        int dimension = world.provider.getDimension();

        for (int attempt = 0; attempt < 3; attempt++) {
            int x = chunkX * 16 + 4 + random.nextInt(8);
            int z = chunkZ * 16 + 4 + random.nextInt(8);
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 8 || surface.getY() > world.getActualHeight() - 14) continue;

            if (dimension == DarkDimensions.ABYSS_ID) {
                if (random.nextInt(100) < 38) generateAbyssMonolith(world, random, surface);
                generateDeposit(world, random, x, surface.getY() - 8 - random.nextInt(20), z,
                    Blocks.STONE.getDefaultState(), DarkBlocks.GLOOM_ORE.getDefaultState());
            } else if (dimension == DarkDimensions.ASHEN_ID) {
                if (random.nextInt(100) < 42) generateAshenBastion(world, random, surface);
                generateDeposit(world, random, x, surface.getY() - 8 - random.nextInt(24), z,
                    Blocks.STONE.getDefaultState(), DarkBlocks.ASHEN_ORE.getDefaultState());
            } else {
                if (random.nextInt(100) < 34) generateForgottenCourt(world, random, surface);
                generateDeposit(world, random, x, surface.getY() - 8 - random.nextInt(22), z,
                    Blocks.STONE.getDefaultState(), DarkBlocks.FROST_CRYSTAL_ORE.getDefaultState());
            }
        }
    }

    private static void generateAbyssMonolith(World world, Random random, BlockPos surface) {
        int[][] corners = {{-2,-2},{-2,2},{2,-2},{2,2}};
        for (int[] corner : corners) {
            int height = 2 + random.nextInt(4);
            for (int y = 0; y < height; y++) {
                BlockPos pos = surface.up(y).add(corner[0], 0, corner[1]);
                if (!world.isAirBlock(pos)) break;
                world.setBlockState(pos, DarkBlocks.CORRUPTED_STONE.getDefaultState(), 2);
            }
        }
        BlockPos core = surface.up(1);
        if (world.isAirBlock(core)) world.setBlockState(core, DarkBlocks.GLOOM_ORE.getDefaultState(), 2);
        placeStonePatch(world, surface.down(), 2, DarkBlocks.CORRUPTED_STONE.getDefaultState());
    }

    private static void generateAshenBastion(World world, Random random, BlockPos surface) {
        int radius = 3;
        placeStonePatch(world, surface.down(), radius, DarkBlocks.ASHSTONE.getDefaultState());
        for (int side = -radius; side <= radius; side++) {
            int wallHeight = 1 + random.nextInt(4);
            if (random.nextInt(100) < 28) continue;
            for (int y = 0; y < wallHeight; y++) {
                setIfAir(world, surface.up(y).add(side, 0, -radius), DarkBlocks.ASHSTONE_BRICKS.getDefaultState());
                setIfAir(world, surface.up(y).add(side, 0, radius), DarkBlocks.ASHSTONE_BRICKS.getDefaultState());
            }
        }
        for (int x : new int[]{-radius, radius}) for (int z : new int[]{-radius, radius}) {
            setIfAir(world, surface.up(1).add(x, 0, z), DarkBlocks.CRACKED_ASHSTONE_BRICKS.getDefaultState());
        }
    }

    private static void generateForgottenCourt(World world, Random random, BlockPos surface) {
        int radius = 3;
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (random.nextInt(100) < 86) {
                BlockPos floor = surface.down().add(dx, 0, dz);
                if (world.getBlockState(floor).getBlock() == Blocks.STONE
                    || world.getBlockState(floor).getBlock() == Blocks.GRASS
                    || world.getBlockState(floor).getBlock() == Blocks.DIRT) {
                    world.setBlockState(floor, DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState(), 2);
                }
            }
        }
        for (int x : new int[]{-radius, radius}) for (int z : new int[]{-radius, radius}) {
            int height = 2 + random.nextInt(4);
            for (int y = 0; y < height; y++)
                setIfAir(world, surface.up(y).add(x, 0, z), DarkBlocks.ANCIENT_STONE.getDefaultState());
            setIfAir(world, surface.up(height).add(x, 0, z), DarkBlocks.CRACKED_ANCIENT_STONE.getDefaultState());
        }
        setIfAir(world, surface, DarkBlocks.ANCIENT_STONE.getDefaultState());
    }

    private static void placeStonePatch(World world, BlockPos center, int radius, IBlockState state) {
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            if (dx * dx + dz * dz > radius * radius + 1) continue;
            BlockPos pos = center.add(dx, 0, dz);
            if (world.getBlockState(pos).getBlock() == Blocks.STONE)
                world.setBlockState(pos, state, 2);
        }
    }

    private static void setIfAir(World world, BlockPos pos, IBlockState state) {
        if (world.isAirBlock(pos)) world.setBlockState(pos, state, 2);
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
