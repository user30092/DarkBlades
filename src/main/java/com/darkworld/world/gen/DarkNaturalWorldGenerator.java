package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Biome-specific large natural features; all writes remain in the owning chunk. */
public final class DarkNaturalWorldGenerator implements IWorldGenerator {
    private static final IBlockState LOG = DarkBlocks.ROOTBOUND_LOG.getDefaultState();
    private static final IBlockState LEAVES = DarkBlocks.ROOTBOUND_LEAVES.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        for (int attempt = 0; attempt < 8; attempt++) {
            int x = chunkX * 16 + 2 + random.nextInt(12), z = chunkZ * 16 + 2 + random.nextInt(12);
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 2 || surface.getY() >= world.getActualHeight() - 10) continue;
            Biome biome = world.getBiome(surface);
            if (biome == DarkBiomes.DEAD_FOREST) {
                if (random.nextInt(100) < 48) generateDeadTree(world, random, surface);
            } else if (biome == DarkBiomes.ANCIENT_THICKET) {
                if (random.nextInt(100) < 68) generateLeafyTree(world, random, surface);
            } else if (biome == DarkBiomes.BLACK_MARSH) {
                if (random.nextInt(100) < 24) generateLeafyTree(world, random, surface);
            } else if (biome == DarkBiomes.ASHEN_WASTES || biome == DarkBiomes.CURSED_MOUNTAINS) {
                if (random.nextInt(100) < 22) generateBoulder(world, random, surface);
            } else if (biome == DarkBiomes.FROSTLANDS) {
                if (random.nextInt(100) < 30) generateIceSpire(world, random, surface);
            }
        }
    }

    private static boolean validTreeSite(World world, BlockPos ground) {
        if (ground.getY() < 1 || ground.getY() > world.getActualHeight() - 10) return false;
        Block block = world.getBlockState(ground).getBlock();
        return block == DarkBlocks.DEAD_SOIL || block == DarkBlocks.MARSH_MUD
                || block == DarkBlocks.ROOTBOUND_SOIL;
    }

    private static void generateDeadTree(World world, Random random, BlockPos surface) {
        BlockPos ground = surface.down();
        if (!validTreeSite(world, ground)) return;
        int height = 4 + random.nextInt(3);
        if (!clearTrunk(world, ground, height + 2)) return;
        for (int y = 1; y <= height; y++) world.setBlockState(ground.up(y), LOG, 2);
        for (int limb = 0; limb < 2; limb++) {
            int branchY = Math.max(2, height - 1 - limb);
            int dx = random.nextBoolean() ? 1 : -1, dz = random.nextBoolean() ? 1 : -1;
            BlockPos branch = ground.up(branchY);
            putIfReplaceable(world, branch.add(dx, 0, 0), LOG);
            putIfReplaceable(world, branch.add(dx, 1, dz), LOG);
            if (random.nextBoolean()) putIfReplaceable(world, branch.add(dx * 2, 1, dz), LOG);
        }
        for (int i = 0; i < 2; i++) {
            BlockPos twig = ground.add(random.nextInt(5) - 2, 1 + random.nextInt(2), random.nextInt(5) - 2);

        }
    }

    private static void generateLeafyTree(World world, Random random, BlockPos surface) {
        BlockPos ground = surface.down();
        if (!validTreeSite(world, ground)) return;
        int height = 5 + random.nextInt(4);
        if (!clearTrunk(world, ground, height + 2)) return;
        for (int y = 1; y <= height; y++) world.setBlockState(ground.up(y), LOG, 2);
        for (int limb = 0; limb < 2; limb++) {
            int branchY = Math.max(2, height - 2 - limb);
            int dx = random.nextBoolean() ? 1 : -1, dz = random.nextBoolean() ? 1 : -1;
            BlockPos branch = ground.up(branchY);
            putIfReplaceable(world, branch.add(dx, 0, 0), LOG);
            putIfReplaceable(world, branch.add(dx, 1, dz), LOG);
            putIfReplaceable(world, branch.add(dx, 2, dz), LEAVES);
        }
        BlockPos crown = ground.up(height);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            for (int dy = 0; dy <= 2; dy++) {
                int distance = Math.abs(dx) + Math.abs(dz) + dy;
                if (distance <= 4 && random.nextInt(100) < 88)
                    putIfReplaceable(world, crown.add(dx, dy, dz), LEAVES);
            }
        putIfReplaceable(world, crown.up(3), LEAVES);
    }

    private static boolean clearTrunk(World world, BlockPos ground, int height) {
        for (int y = 1; y <= height; y++) if (!replaceable(world, ground.up(y))) return false;
        return true;
    }

    private static void generateBoulder(World world, Random random, BlockPos surface) {
        BlockPos ground = surface.down();
        Block support = world.getBlockState(ground).getBlock();
        if (support != DarkBlocks.ASHSTONE && support != DarkBlocks.DARKSTONE
                && support != DarkBlocks.CORRUPTED_STONE) return;
        int radius = 1 + random.nextInt(2);
        IBlockState rock = support == DarkBlocks.ASHSTONE ? DarkBlocks.ASHSTONE.getDefaultState()
                : support == DarkBlocks.DARKSTONE ? DarkBlocks.DARKSTONE.getDefaultState()
                : DarkBlocks.CORRUPTED_STONE.getDefaultState();
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++)
            for (int dy = 0; dy <= radius; dy++) {
                if (dx * dx + dz * dz + dy * dy > radius * radius + 1) continue;
                BlockPos target = ground.up(dy + 1).add(dx, 0, dz);
                if (world.isAirBlock(target)) world.setBlockState(target, rock, 2);
            }
    }

    private static void generateIceSpire(World world, Random random, BlockPos surface) {
        Block ground = world.getBlockState(surface.down()).getBlock();
        if (ground != DarkBlocks.FROSTSTONE) return;
        int height = 2 + random.nextInt(4);
        for (int y = 0; y < height; y++) {
            BlockPos target = surface.up(y);
            if (!world.isAirBlock(target)) break;
            world.setBlockState(target, DarkBlocks.FROSTSTONE.getDefaultState(), 2);
        }
    }

    private static boolean replaceable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        return state.getMaterial() == Material.AIR || state.getBlock() == DarkBlocks.ROOTBOUND_LEAVES;
    }
    private static void putIfReplaceable(World world, BlockPos pos, IBlockState state) {
        if (replaceable(world, pos)) world.setBlockState(pos, state, 2);
    }
}
