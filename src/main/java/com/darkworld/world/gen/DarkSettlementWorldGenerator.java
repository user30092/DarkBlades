package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.world.biome.DarkBiomes;
import com.darkworld.block.DarkBlocks;
import com.darkworld.entity.EntitySettlementNPC;
import com.darkworld.entity.SettlementProfession;
import com.darkworld.world.settlement.SettlementMapData;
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

/** Small abandoned stone hamlet. Every building is placed inside its candidate chunk. */
public final class DarkSettlementWorldGenerator implements IWorldGenerator {
    private static final ResourceLocation LOOT = new ResourceLocation("dark", "chests/hamlet");
    private static final IBlockState FOUNDATION = DarkBlocks.DARKSTONE_BRICKS.getDefaultState();
    private static final IBlockState WALL = DarkBlocks.RUIN_BRICK.getDefaultState();
    private static final IBlockState PILLAR = DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState();
    private static final IBlockState ROOF = DarkBlocks.ASHSTONE_BRICKS.getDefaultState();

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0
                || !DarkStructurePlacement.isCandidate(world, chunkX, chunkZ, 2)
                || random.nextInt(100) >= 3) return;
        int x = chunkX * 16 + 2, z = chunkZ * 16 + 2;
        BlockPos center = new BlockPos(x + 6, 0, z + 6);
        Biome biome = world.getBiome(world.getHeight(center));
        if (biome != DarkBiomes.FORGOTTEN_PLAINS && biome != DarkBiomes.ANCIENT_THICKET) return;
        int y = world.getHeight(center).getY();
        if (y < 3 || y > world.getActualHeight() - 8 || !validSite(world, x, z, y, biome)) return;

        hut(world, x + 1, y, z + 1);
        hut(world, x + 9, y, z + 1);
        hut(world, x + 5, y, z + 9);
        for (int dx = 5; dx <= 7; dx++) for (int dz = 5; dz <= 7; dz++)
            world.setBlockState(new BlockPos(x + dx, y - 1, z + dz), DarkBlocks.PEAT_BRICKS.getDefaultState(), 2);

        BlockPos chest = new BlockPos(x + 6, y, z + 6);
        world.setBlockState(chest, Blocks.CHEST.getDefaultState(), 2);
        TileEntity tile = world.getTileEntity(chest);
        if (tile instanceof TileEntityChest) ((TileEntityChest) tile).setLootTable(LOOT, random.nextLong());
        world.setBlockState(new BlockPos(x + 6, y + 1, z + 5), Blocks.TORCH.getDefaultState(), 2);

        // Most hamlets are empty; a few retain one guarded survivor with a useful trade.
        if (random.nextInt(100) < 38) {
            EntitySettlementNPC survivor = new EntitySettlementNPC(world);
            SettlementProfession profession = SettlementProfession.forSettlementRoll(
                    random.nextInt(100), biome == DarkBiomes.ANCIENT_THICKET);
            survivor.setProfession(profession);
            survivor.setPosition(x + 3.5D, y, z + 3.5D);
            BlockPos home;
            BlockPos work;
            switch (profession) {
                case BLACKSMITH:
                    home = new BlockPos(x + 7, y, z + 11);
                    work = new BlockPos(x + 11, y, z + 3);
                    break;
                case ASH_KEEPER:
                    home = new BlockPos(x + 11, y, z + 3);
                    work = new BlockPos(x + 7, y, z + 11);
                    break;
                case VOID_ACOLYTE:
                    home = new BlockPos(x + 7, y, z + 11);
                    work = new BlockPos(x + 3, y, z + 3);
                    break;
                case ANCIENT_SENTINEL:
                    home = new BlockPos(x + 11, y, z + 3);
                    work = new BlockPos(x + 7, y, z + 6);
                    break;
                case TRADER:
                default:
                    home = new BlockPos(x + 3, y, z + 3);
                    work = new BlockPos(x + 7, y, z + 6);
                    break;
            }
            survivor.setRoutinePositions(home, work);
            world.spawnEntity(survivor);
        }
        SettlementMapData map = SettlementMapData.get(world);
        if (map != null) map.register(world, x + 6, z + 6,
                biome.getRegistryName() == null ? "forgotten_region" : biome.getRegistryName().getPath());
    }

    private static boolean validSite(World world, int x, int z, int y, Biome biome) {
        for (int dx = 0; dx < 14; dx++) for (int dz = 0; dz < 14; dz++) {
            BlockPos top = world.getHeight(new BlockPos(x + dx, 0, z + dz));
            if (Math.abs(top.getY() - y) > 1 || world.getBiome(top) != biome) return false;
            IBlockState ground = world.getBlockState(top.down());
            if (ground.getBlock() != DarkBlocks.ROOTBOUND_SOIL
                    && ground.getBlock() != DarkBlocks.DEAD_SOIL) return false;
            for (int dy = 0; dy < 5; dy++) if (!world.isAirBlock(top.up(dy))) return false;
        }
        return true;
    }

    private static void hut(World world, int x, int y, int z) {
        for (int dx = 0; dx < 5; dx++) for (int dz = 0; dz < 5; dz++) {
            world.setBlockState(new BlockPos(x + dx, y - 1, z + dz), FOUNDATION, 2);
            for (int dy = 0; dy < 3; dy++) {
                boolean edge = dx == 0 || dx == 4 || dz == 0 || dz == 4;
                if (edge) world.setBlockState(new BlockPos(x + dx, y + dy, z + dz), WALL, 2);
            }
            world.setBlockState(new BlockPos(x + dx, y + 3, z + dz), ROOF, 2);
        }
        for (int dz = 1; dz <= 3; dz++) {
            world.setBlockState(new BlockPos(x, y, z + dz), PILLAR, 2);
            world.setBlockState(new BlockPos(x + 4, y, z + dz), PILLAR, 2);
        }
        world.setBlockToAir(new BlockPos(x + 2, y, z));
        world.setBlockToAir(new BlockPos(x + 2, y + 1, z));
        world.setBlockState(new BlockPos(x + 1, y + 1, z), Blocks.GLASS_PANE.getDefaultState(), 2);
        world.setBlockState(new BlockPos(x + 3, y + 1, z + 4), Blocks.GLASS_PANE.getDefaultState(), 2);
        world.setBlockState(new BlockPos(x + 2, y + 3, z + 2), PILLAR, 2);
    }
}
