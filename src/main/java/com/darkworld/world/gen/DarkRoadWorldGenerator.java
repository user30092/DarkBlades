package com.darkworld.world.gen;
import java.util.Random;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;

/** Chunk-aligned gravel tracks through Forgotten Plains. */
public final class DarkRoadWorldGenerator implements IWorldGenerator {
 @Override public void generate(Random random,int chunkX,int chunkZ,World world,IChunkGenerator generator,IChunkProvider provider){
  if(world.isRemote||world.provider.getDimension()!=0)return;
  int centerX=chunkX*16+8,centerZ=chunkZ*16+8;
  if(world.getBiome(world.getHeight(new BlockPos(centerX,0,centerZ)))!=DarkBiomes.FORGOTTEN_PLAINS)return;
  for(int x=0;x<16;x++)for(int dz=-1;dz<=1;dz++){
   int wx=chunkX*16+x,wz=centerZ+dz;
   BlockPos top=world.getHeight(new BlockPos(wx,0,wz));
   if(world.getBiome(top)==DarkBiomes.FORGOTTEN_PLAINS){
    BlockPos ground=top.down();
    if(world.getBlockState(ground).getBlock()==Blocks.GRASS||world.getBlockState(ground).getBlock()==Blocks.DIRT)
     world.setBlockState(ground,Blocks.GRAVEL.getDefaultState(),2);
   }
  }
 }
}