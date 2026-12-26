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

/** Chunk-contained partially collapsed ruin. */
public final class DarkRuinWorldGenerator implements IWorldGenerator {
    private static final IBlockState FLOOR = DarkBlocks.RUIN_BRICK.getDefaultState();
    private static final IBlockState WALL = DarkBlocks.RUIN_BRICK_MOSSY.getDefaultState();
    private static final IBlockState PILLAR = DarkBlocks.ANCIENT_STONE.getDefaultState();
    private static final IBlockState ALTAR = DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState();
    private static final IBlockState CRACKED = DarkBlocks.RUIN_BRICK_CRACKED.getDefaultState();
    private static final IBlockState MOSSY = DarkBlocks.RUIN_BRICK_MOSSY.getDefaultState();
    private static final ResourceLocation RUIN_LOOT = new ResourceLocation("dark", "chests/ruins");

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.isRemote || world.provider.getDimension() != 0
                || !DarkStructurePlacement.isCandidate(world, chunkX, chunkZ, 0)) return;
        int x = chunkX * 16 + 3 + random.nextInt(10), z = chunkZ * 16 + 3 + random.nextInt(10);
        BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
        Biome biome = world.getBiome(surface);
        if ((biome != DarkBiomes.DEAD_FOREST && biome != DarkBiomes.FORGOTTEN_PLAINS
                && biome != DarkBiomes.ANCIENT_THICKET) || random.nextInt(100) >= 9) return;
        int radius = 3, y = surface.getY();
        if (y < 2 || y > world.getActualHeight() - 8 || !validSite(world, x, z, y, radius, biome)) return;
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            int roll = random.nextInt(100);
            if (roll < 82) world.setBlockState(new BlockPos(x + dx, y - 1, z + dz),
                    roll < 9 ? CRACKED : roll < 18 ? MOSSY : FLOOR, 2);
        }
        for (int side = -radius + 1; side < radius; side++) {
            if (random.nextInt(100) >= 24) addBrokenWall(world, random, x + side, y, z - radius);
            if (random.nextInt(100) >= 24) addBrokenWall(world, random, x + side, y, z + radius);
            if (random.nextInt(100) >= 35) addBrokenWall(world, random, x - radius, y, z + side);
            if (random.nextInt(100) >= 35) addBrokenWall(world, random, x + radius, y, z + side);
        }
        for (int cx : new int[]{-radius, radius}) for (int cz : new int[]{-radius, radius}) {
            int height = 1 + random.nextInt(4);
            for (int dy = 0; dy < height; dy++)
                world.setBlockState(new BlockPos(x + cx, y + dy, z + cz), PILLAR, 2);
        }
        world.setBlockState(new BlockPos(x, y, z), ALTAR, 2);
        BlockPos chestPos = new BlockPos(x + 1, y, z + 1);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chestPos);
        if (tile instanceof TileEntityChest) ((TileEntityChest) tile).setLootTable(RUIN_LOOT, random.nextLong());
        for (int i = 0; i < 4; i++) {
            BlockPos rubble = new BlockPos(x + random.nextInt(5) - 2, y, z + 2);
            if (world.isAirBlock(rubble)) world.setBlockState(rubble, MOSSY, 2);
        }
    }

    private static boolean validSite(World world, int x, int z, int y, int radius, Biome biome) {
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            BlockPos top = world.getHeight(new BlockPos(x + dx, 0, z + dz));
            if (Math.abs(top.getY() - y) > 1 || world.getBiome(top) != biome) return false;
            IBlockState ground = world.getBlockState(top.down());
            if (ground.getBlock() != Blocks.GRASS && ground.getBlock() != Blocks.DIRT
                        && ground.getBlock() != Blocks.STONE && ground.getBlock() != DarkBlocks.DEAD_SOIL
                        && ground.getBlock() != DarkBlocks.ROOTBOUND_SOIL) return false;
            for (int dy = 0; dy < 5; dy++) if (!world.isAirBlock(top.up(dy))) return false;
        }
        return true;
    }

    private static void addBrokenWall(World world, Random random, int x, int y, int z) {
        int height = 1 + random.nextInt(3);
        for (int dy = 0; dy < height; dy++)
            world.setBlockState(new BlockPos(x, y + dy, z), random.nextInt(100) < 35 ? WALL : FLOOR, 2);
    }
}
