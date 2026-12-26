package com.darkworld.world.gen;

import java.util.Random;

import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Seeded, chunk-contained shrines and watchtowers for remote exploration. */
public final class DarkLandmarkWorldGenerator implements IWorldGenerator {
    private static final ResourceLocation SHRINE_LOOT = new ResourceLocation("dark", "chests/shrine");
    private static final ResourceLocation TOWER_LOOT = new ResourceLocation("dark", "chests/watchtower");
    private static final IBlockState STONE = Blocks.STONEBRICK.getDefaultState();
    private static final IBlockState SHRINE_BRICK = DarkBlocks.RUIN_BRICK.getDefaultState();
    private static final IBlockState MOSS = Blocks.MOSSY_COBBLESTONE.getDefaultState();
    private static final IBlockState DARK = Blocks.NETHER_BRICK.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0
                || !DarkStructurePlacement.isCandidate(world, chunkX, chunkZ, 3)
                || random.nextInt(100) >= 7) return;

        int x = chunkX * 16 + 4;
        int z = chunkZ * 16 + 4;
        BlockPos sample = new BlockPos(x + 3, 0, z + 3);
        BlockPos surface = world.getHeight(sample);
        Biome biome = world.getBiome(surface);
        int y = surface.getY();
        if (y < 3 || y > world.getActualHeight() - 12 || !flatSite(world, x, z, y, biome)) return;

        boolean shrine = biome == DarkBiomes.ANCIENT_THICKET || biome == DarkBiomes.FROSTLANDS;
        boolean tower = biome == DarkBiomes.DEAD_FOREST || biome == DarkBiomes.FORGOTTEN_PLAINS
                || biome == DarkBiomes.CURSED_MOUNTAINS;
        if (shrine) buildShrine(world, random, x, y, z);
        else if (tower) buildTower(world, random, x, y, z);
    }

    private static boolean flatSite(World world, int x, int z, int y, Biome biome) {
        for (int dx = 0; dx < 8; dx++) {
            for (int dz = 0; dz < 8; dz++) {
                BlockPos top = world.getHeight(new BlockPos(x + dx, 0, z + dz));
                if (Math.abs(top.getY() - y) > 1 || world.getBiome(top) != biome) return false;
                IBlockState ground = world.getBlockState(top.down());
                if (ground.getBlock() != Blocks.GRASS && ground.getBlock() != Blocks.DIRT
                        && ground.getBlock() != Blocks.STONE && ground.getBlock() != Blocks.PACKED_ICE) return false;
                for (int dy = 0; dy < 9; dy++) {
                    if (!world.isAirBlock(top.up(dy))) return false;
                }
            }
        }
        return true;
    }

    private static void buildShrine(World world, Random random, int x, int y, int z) {
        for (int dx = 0; dx < 8; dx++) {
            for (int dz = 0; dz < 8; dz++) {
                BlockPos pos = new BlockPos(x + dx, y - 1, z + dz);
                world.setBlockState(pos, (dx == 0 || dx == 7 || dz == 0 || dz == 7) ? MOSS : SHRINE_BRICK, 2);
            }
        }
        for (int dx = 1; dx <= 6; dx++) {
            for (int dz = 1; dz <= 6; dz++) {
                if (dx == 1 || dx == 6 || dz == 1 || dz == 6) {
                    world.setBlockState(new BlockPos(x + dx, y, z + dz), SHRINE_BRICK, 2);
                    if ((dx + dz) % 2 == 0) {
                        world.setBlockState(new BlockPos(x + dx, y + 1, z + dz),
                                Blocks.IRON_BARS.getDefaultState(), 2);
                    }
                }
            }
        }
        for (int dx = 2; dx <= 5; dx++) {
            for (int dz = 2; dz <= 5; dz++) {
                world.setBlockState(new BlockPos(x + dx, y + 3, z + dz), DARK, 2);
            }
        }

        world.setBlockState(new BlockPos(x + 3, y, z + 3), Blocks.GLOWSTONE.getDefaultState(), 2);
        BlockPos chest = new BlockPos(x + 5, y, z + 5);
        world.setBlockState(chest, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chest);
        if (tile instanceof TileEntityChest) {
            ((TileEntityChest) tile).setLootTable(SHRINE_LOOT, random.nextLong());
        }
    }

    private static void buildTower(World world, Random random, int x, int y, int z) {
        for (int dx = 0; dx < 7; dx++) {
            for (int dz = 0; dz < 7; dz++) {
                if (dx == 0 || dx == 6 || dz == 0 || dz == 6) {
                    world.setBlockState(new BlockPos(x + dx, y - 1, z + dz), MOSS, 2);
                }
            }
        }
        for (int level = 0; level < 7; level++) {
            int yy = y + level;
            for (int dx = 0; dx < 7; dx++) {
                for (int dz = 0; dz < 7; dz++) {
                    boolean corner = (dx == 0 || dx == 6) && (dz == 0 || dz == 6);
                    if (corner) {
                        world.setBlockState(new BlockPos(x + dx, yy, z + dz), level == 6 ? DARK : STONE, 2);
                    }
                }
            }
        }
        for (int dx = 1; dx <= 5; dx++) {
            for (int dz = 1; dz <= 5; dz++) {
                if (dx == 1 || dx == 5 || dz == 1 || dz == 5) {
                    world.setBlockState(new BlockPos(x + dx, y + 6, z + dz), DARK, 2);
                }
            }
        }
        for (int level = 1; level <= 5; level++) {
            world.setBlockState(new BlockPos(x + 3, y + level, z + 3), STONE, 2);
        }
        for (int level = 1; level <= 4; level++) {
            world.setBlockState(new BlockPos(x + 3, y + level, z + 2), Blocks.LADDER.getDefaultState(), 2);
        }
        world.setBlockState(new BlockPos(x + 3, y + 5, z + 3), Blocks.TORCH.getDefaultState(), 2);
        BlockPos chest = new BlockPos(x + 4, y + 1, z + 4);
        world.setBlockState(chest, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chest);
        if (tile instanceof TileEntityChest) {
            ((TileEntityChest) tile).setLootTable(TOWER_LOOT, random.nextLong());
        }
    }
}
