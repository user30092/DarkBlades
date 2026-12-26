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

/** Rare compact fortress using region-matched stonework. */
public final class DarkFortressWorldGenerator implements IWorldGenerator {
    private static final ResourceLocation LOOT = new ResourceLocation("dark", "chests/fortress");
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0
                || !DarkStructurePlacement.isCandidate(world, chunkX, chunkZ, 4)
                || random.nextInt(100) >= 2) return;
        int x = chunkX * 16 + 2, z = chunkZ * 16 + 2;
        BlockPos center = world.getHeight(new BlockPos(x + 6, 0, z + 6));
        Biome biome = world.getBiome(center);
        if (biome != DarkBiomes.CURSED_MOUNTAINS && biome != DarkBiomes.ASHEN_WASTES) return;
        IBlockState wall = (biome == DarkBiomes.ASHEN_WASTES ? DarkBlocks.ASHSTONE_BRICKS
                : DarkBlocks.DARKSTONE_BRICKS).getDefaultState();
        IBlockState trim = (biome == DarkBiomes.ASHEN_WASTES ? DarkBlocks.CRACKED_ASHSTONE_BRICKS
                : DarkBlocks.CRACKED_DARKSTONE_BRICKS).getDefaultState();
        int y = center.getY();
        if (y < 4 || y > world.getActualHeight() - 10 || !valid(world, x, z, y, biome)) return;
        for (int dx = 0; dx < 12; dx++) for (int dz = 0; dz < 12; dz++) {
            boolean edge = dx == 0 || dx == 11 || dz == 0 || dz == 11;
            if (edge) for (int dy = 0; dy < 5; dy++)
                world.setBlockState(new BlockPos(x + dx, y + dy, z + dz), wall, 2);
            else if (dx >= 4 && dx <= 7 && dz >= 4 && dz <= 7)
                world.setBlockState(new BlockPos(x + dx, y, z + dz), trim, 2);
        }
        for (int[] corner : new int[][]{{0,0},{0,11},{11,0},{11,11}}) {
            for (int dy = 0; dy < 8; dy++)
                world.setBlockState(new BlockPos(x + corner[0], y + dy, z + corner[1]), trim, 2);
            world.setBlockState(new BlockPos(x + corner[0], y + 8, z + corner[1]), wall, 2);
        }
        for (int dx = 4; dx <= 7; dx++) for (int dz = 4; dz <= 7; dz++) {
            if (dx == 4 || dx == 7 || dz == 4 || dz == 7) {
                world.setBlockState(new BlockPos(x + dx, y + 1, z + dz), wall, 2);
                world.setBlockState(new BlockPos(x + dx, y + 2, z + dz), wall, 2);
            }
        }
        world.setBlockToAir(new BlockPos(x + 5, y + 1, z));
        world.setBlockToAir(new BlockPos(x + 5, y + 2, z));
        BlockPos chest = new BlockPos(x + 6, y + 1, z + 6);
        world.setBlockState(chest, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chest);
        if (tile instanceof TileEntityChest) ((TileEntityChest) tile).setLootTable(LOOT, random.nextLong());
    }

    private static boolean valid(World world, int x, int z, int y, Biome biome) {
        for (int dx = 0; dx < 12; dx++) for (int dz = 0; dz < 12; dz++) {
            BlockPos top = world.getHeight(new BlockPos(x + dx, 0, z + dz));
            if (Math.abs(top.getY() - y) > 2 || world.getBiome(top) != biome) return false;
            IBlockState ground = world.getBlockState(top.down());
            if (ground.getBlock() != Blocks.STONE && ground.getBlock() != DarkBlocks.DARKSTONE
                    && ground.getBlock() != DarkBlocks.ASHSTONE) return false;
            for (int dy = 0; dy < 9; dy++) if (!world.isAirBlock(top.up(dy))) return false;
        }
        return true;
    }
}
