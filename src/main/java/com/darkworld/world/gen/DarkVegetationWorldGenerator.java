package com.darkworld.world.gen;

import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Authored regional undergrowth. Only snow remains a vanilla environmental layer. */
public final class DarkVegetationWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator generator, IChunkProvider provider) {
        if (world.isRemote || world.provider.getDimension() != 0) return;
        for (int attempt = 0; attempt < 28; attempt++) {
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            BlockPos surface = world.getHeight(new BlockPos(x, 0, z));
            if (surface.getY() < 2 || !world.isAirBlock(surface)) continue;
            Biome biome = world.getBiome(surface);
            BlockPos ground = surface.down();
            Block support = world.getBlockState(ground).getBlock();

            if (biome == DarkBiomes.FROSTLANDS) {
                if (random.nextInt(100) < 22 && support == DarkBlocks.FROSTSTONE
                        && Blocks.SNOW_LAYER.canPlaceBlockAt(world, surface)) {
                    world.setBlockState(surface, Blocks.SNOW_LAYER.getDefaultState(), 2);
                }
                continue;
            }

            int chance;
            if (biome == DarkBiomes.DEAD_FOREST) chance = 48;
            else if (biome == DarkBiomes.BLACK_MARSH) chance = 38;
            else if (biome == DarkBiomes.ASHEN_WASTES) chance = 32;
            else if (biome == DarkBiomes.FORGOTTEN_PLAINS) chance = 68;
            else if (biome == DarkBiomes.CURSED_MOUNTAINS) chance = 16;
            else if (biome == DarkBiomes.ANCIENT_THICKET) chance = 58;
            else chance = 0;

            if (chance > 0 && random.nextInt(100) < chance
                    && DarkBlocks.ROOTBOUND_SPROUT.canPlaceBlockAt(world, surface)) {
                world.setBlockState(surface, DarkBlocks.ROOTBOUND_SPROUT.getDefaultState(), 2);
            }
        }
    }
}
