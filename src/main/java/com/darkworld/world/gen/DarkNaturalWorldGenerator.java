package com.darkworld.world.gen;

import java.util.Random;

import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraft.block.material.Material;

/**
 * Seed-deterministic, chunk-scoped natural features for the first DarkBlades biomes.
 * All placement is performed by the server world-generation pipeline.
 */
public final class DarkNaturalWorldGenerator implements IWorldGenerator {
    private static final IBlockState LOG = Blocks.LOG.getDefaultState();
    private static final IBlockState LEAVES = Blocks.LEAVES.getDefaultState()
        .withProperty(BlockLeaves.DECAYABLE, Boolean.FALSE)
        .withProperty(BlockLeaves.CHECK_DECAY, Boolean.FALSE);

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;

        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;
        for (int attempt = 0; attempt < 7; attempt++) {
            int x = baseX + random.nextInt(16) + 8;
            int z = baseZ + random.nextInt(16) + 8;
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            Biome biome = world.getBiome(surface);

            if (biome == DarkBiomes.DEAD_FOREST) {
                if (random.nextInt(100) < 48) generateTree(world, random, surface, false, true);
            } else if (biome == DarkBiomes.ANCIENT_THICKET) {
                if (random.nextInt(100) < 68) generateTree(world, random, surface, true, false);
            } else if (biome == DarkBiomes.BLACK_MARSH) {
                if (random.nextInt(100) < 24) generateTree(world, random, surface, true, false);
            } else if (biome == DarkBiomes.ASHEN_WASTES || biome == DarkBiomes.CURSED_MOUNTAINS) {
                if (random.nextInt(100) < 22) generateBoulder(world, random, surface);
            }
        }
    }

    private static boolean generateTree(World world, Random random, BlockPos surface,
                                        boolean leafy, boolean dead) {
        BlockPos ground = surface.down();
        IBlockState groundState = world.getBlockState(ground);
        if (ground.getY() < 1 || ground.getY() > world.getActualHeight() - 8
                || (groundState.getBlock() != Blocks.GRASS
                    && groundState.getBlock() != Blocks.DIRT
                    && groundState.getBlock() != Blocks.MYCELIUM)) return false;

        int height = dead ? 4 + random.nextInt(3) : 5 + random.nextInt(4);
        BlockPos top = ground.up(height + 2);
        if (top.getY() >= world.getActualHeight()) return false;
        for (int y = 1; y <= height + 2; y++) {
            if (!isReplaceable(world, ground.up(y))) return false;
        }

        for (int y = 1; y <= height; y++) world.setBlockState(ground.up(y), LOG, 2);

        for (int branch = 0; branch < 2; branch++) {
            int branchY = Math.max(2, height - 1 - branch);
            int dx = random.nextBoolean() ? 1 : -1;
            int dz = random.nextBoolean() ? 1 : -1;
            BlockPos branchBase = ground.up(branchY);
            placeIfReplaceable(world, branchBase.add(dx, 0, 0), LOG);
            placeIfReplaceable(world, branchBase.add(dx, 1, dz), LOG);
            if (leafy) {
                placeLeaves(world, branchBase.add(dx, 2, dz));
                placeLeaves(world, branchBase.add(dx + 1, 1, dz));
                placeLeaves(world, branchBase.add(dx - 1, 1, dz));
            }
        }

        if (leafy) {
            BlockPos crown = ground.up(height);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        if (Math.abs(dx) + Math.abs(dz) + dy <= 4 && random.nextInt(100) < 88) {
                            placeLeaves(world, crown.add(dx, dy, dz));
                        }
                    }
                }
            }
        } else {
            for (int i = 0; i < 2; i++) {
                BlockPos bush = ground.add(random.nextInt(7) - 3, 1, random.nextInt(7) - 3);
                if (world.isAirBlock(bush)) world.setBlockState(bush, Blocks.DEADBUSH.getDefaultState(), 2);
            }
        }
        return true;
    }

    private static void generateBoulder(World world, Random random, BlockPos surface) {
        BlockPos ground = surface.down();
        IBlockState groundState = world.getBlockState(ground);
        if (groundState.getBlock() != Blocks.STONE && groundState.getBlock() != Blocks.GRASS
                && groundState.getBlock() != Blocks.DIRT) return;

        int radius = 1 + random.nextInt(2);
        IBlockState rock = random.nextBoolean()
            ? Blocks.MOSSY_COBBLESTONE.getDefaultState()
            : Blocks.COBBLESTONE.getDefaultState();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = 0; dy <= radius; dy++) {
                    if (dx * dx + dz * dz + dy * dy <= radius * radius + 1) {
                        BlockPos pos = ground.up(dy + 1).add(dx, 0, dz);
                        if (world.isAirBlock(pos)) world.setBlockState(pos, rock, 2);
                    }
                }
            }
        }
    }

    private static boolean isReplaceable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return state.getMaterial() == Material.AIR || state.getBlock() instanceof BlockLeaves;
    }

    private static void placeIfReplaceable(World world, BlockPos pos, IBlockState state) {
        if (isReplaceable(world, pos)) world.setBlockState(pos, state, 2);
    }

    private static void placeLeaves(World world, BlockPos pos) {
        if (isReplaceable(world, pos)) world.setBlockState(pos, LEAVES, 2);
    }
}
