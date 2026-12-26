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

/** Compact sealed crypt built from the ancient masonry set. */
public final class DarkCryptWorldGenerator implements IWorldGenerator {
    private static final ResourceLocation LOOT = new ResourceLocation("dark", "chests/crypt");
    private static final IBlockState BRICK = DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState();
    private static final IBlockState MOSS = DarkBlocks.RUIN_BRICK_MOSSY.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0
                || !DarkStructurePlacement.isCandidate(world, chunkX, chunkZ, 1)) return;
        int x = chunkX * 16 + 5 + random.nextInt(6), z = chunkZ * 16 + 5 + random.nextInt(6);
        BlockPos top = world.getHeight(new BlockPos(x, 0, z));
        Biome biome = world.getBiome(top);
        if ((biome != DarkBiomes.DEAD_FOREST && biome != DarkBiomes.CURSED_MOUNTAINS)
                || random.nextInt(100) >= 5) return;
        int y = top.getY();
        if (y < 3 || y > world.getActualHeight() - 7) return;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            BlockPos pos = world.getHeight(new BlockPos(x + dx, 0, z + dz));
            if (Math.abs(pos.getY() - y) > 1 || world.getBiome(pos) != biome) return;
            IBlockState ground = world.getBlockState(pos.down());
            if (ground.getBlock() != Blocks.GRASS && ground.getBlock() != Blocks.DIRT
                    && ground.getBlock() != Blocks.STONE && ground.getBlock() != DarkBlocks.DEAD_SOIL
                    && ground.getBlock() != DarkBlocks.DARKSTONE) return;
            for (int dy = 0; dy < 5; dy++) if (!world.isAirBlock(pos.up(dy))) return;
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            world.setBlockState(new BlockPos(x + dx, y - 1, z + dz), BRICK, 2);
            if (Math.abs(dx) == 2 || Math.abs(dz) == 2)
                world.setBlockState(new BlockPos(x + dx, y, z + dz), MOSS, 2);
        }
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++)
            world.setBlockState(new BlockPos(x + dx, y + 3, z + dz), BRICK, 2);
        BlockPos chestPos = new BlockPos(x, y, z);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chestPos);
        if (tile instanceof TileEntityChest) ((TileEntityChest) tile).setLootTable(LOOT, random.nextLong());
        world.setBlockState(new BlockPos(x, y + 1, z - 2), Blocks.IRON_BARS.getDefaultState(), 2);
    }
}
