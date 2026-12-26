package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.entity.EntityTrialWarden;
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

/** Rare trial arena with weathered masonry, a corruption-marked altar and its guardian. */
public final class DarkTrialGroundWorldGenerator implements IWorldGenerator {
    private static final ResourceLocation LOOT = new ResourceLocation("dark", "chests/trial");
    private static final IBlockState FLOOR = DarkBlocks.DARKSTONE_BRICKS.getDefaultState();
    private static final IBlockState TRIM = DarkBlocks.CRACKED_DARKSTONE_BRICKS.getDefaultState();
    private static final IBlockState CORRUPT = DarkBlocks.CORRUPTED_STONE.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0
                || !DarkStructurePlacement.isCandidate(world, chunkX, chunkZ, 4)
                || random.nextInt(100) >= 3) return;
        int x = chunkX * 16 + 3, z = chunkZ * 16 + 3;
        BlockPos sample = world.getHeight(new BlockPos(x + 5, 0, z + 5));
        Biome biome = world.getBiome(sample);
        if (biome != DarkBiomes.CURSED_MOUNTAINS && biome != DarkBiomes.FORGOTTEN_PLAINS) return;
        int y = sample.getY();
        if (y < 4 || y > world.getActualHeight() - 10 || !validSite(world, x, z, y, biome)) return;
        build(world, random, x, y, z);
        spawnGuardian(world, random, x, y, z);
    }

    private static boolean validSite(World world, int x, int z, int y, Biome biome) {
        for (int dx = 0; dx < 10; dx++) for (int dz = 0; dz < 10; dz++) {
            BlockPos top = world.getHeight(new BlockPos(x + dx, 0, z + dz));
            if (Math.abs(top.getY() - y) > 2 || world.getBiome(top) != biome) return false;
            IBlockState ground = world.getBlockState(top.down());
            if (ground.getBlock() != Blocks.STONE && ground.getBlock() != Blocks.GRASS
                    && ground.getBlock() != Blocks.DIRT && ground.getBlock() != DarkBlocks.DARKSTONE) return false;
            for (int dy = 0; dy < 8; dy++) if (!world.isAirBlock(top.up(dy))) return false;
        }
        return true;
    }

    private static void build(World world, Random random, int x, int y, int z) {
        for (int dx = 0; dx < 10; dx++) for (int dz = 0; dz < 10; dz++) {
            boolean edge = dx == 0 || dx == 9 || dz == 0 || dz == 9;
            boolean inner = dx == 1 || dx == 8 || dz == 1 || dz == 8;
            IBlockState state = edge ? TRIM : (inner ? CORRUPT : FLOOR);
            world.setBlockState(new BlockPos(x + dx, y - 1, z + dz), state, 2);
        }
        int[][] pillars = {{1,1},{1,8},{8,1},{8,8}};
        for (int[] pillar : pillars) {
            for (int dy = 0; dy < 5; dy++)
                world.setBlockState(new BlockPos(x + pillar[0], y + dy, z + pillar[1]),
                        dy == 4 ? TRIM : FLOOR, 2);
            world.setBlockState(new BlockPos(x + pillar[0], y + 5, z + pillar[1]),
                    Blocks.SOUL_SAND.getDefaultState(), 2);
        }
        for (int dx = 4; dx <= 5; dx++) for (int dz = 3; dz <= 6; dz++)
            world.setBlockState(new BlockPos(x + dx, y, z + dz), CORRUPT, 2);
        world.setBlockState(new BlockPos(x + 4, y + 1, z + 4), Blocks.OBSIDIAN.getDefaultState(), 2);
        world.setBlockState(new BlockPos(x + 5, y + 1, z + 5), Blocks.OBSIDIAN.getDefaultState(), 2);
        world.setBlockState(new BlockPos(x + 4, y + 2, z + 4), Blocks.REDSTONE_TORCH.getDefaultState(), 2);
        BlockPos chest = new BlockPos(x + 7, y, z + 5);
        world.setBlockState(chest, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chest);
        if (tile instanceof TileEntityChest) ((TileEntityChest) tile).setLootTable(LOOT, random.nextLong());
    }

    /** The guardian is part of the generated encounter, not a random biome spawn. */
    private static void spawnGuardian(World world, Random random, int x, int y, int z) {
        EntityTrialWarden guardian = new EntityTrialWarden(world);
        guardian.setLocationAndAngles(x + 2.5D, y, z + 5.5D, random.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(guardian);
    }
}
