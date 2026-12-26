package com.darkworld.world.gen;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.BlockPlanks;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
import com.darkworld.world.biome.DarkBiomes;

/** Generates short wooden crossings over existing shallow marsh channels. */
public final class DarkBridgeWorldGenerator implements IWorldGenerator {
 @Override public void generate(Random random,int chunkX,int chunkZ,World world,IChunkGenerator generator,IChunkProvider provider){
  if(world.isRemote||world.provider.getDimension()!=0||random.nextInt(100)>=18)return;
  int z=chunkZ*16+4+random.nextInt(8);
  for(int y=48;y<96;y++){
   int start=-1,end=-1;
   for(int localX=2;localX<=13;localX++){
    int x=chunkX*16+localX;
    boolean water=world.getBlockState(new BlockPos(x,y,z)).getMaterial()==Material.WATER;
    if(water){if(start<0)start=localX;end=localX;}
    else if(start>=0){
     if(end-start>=3&&start>2&&end<13&&validBanks(world,chunkX,z,y,start,end)){
      build(world,chunkX,z,y,start,end);
      return;
     }
     start=-1;end=-1;
    }
   }
   if(start>=0&&end-start>=3&&start>2&&end<13&&validBanks(world,chunkX,z,y,start,end)){
    build(world,chunkX,z,y,start,end);return;
   }
  }
 }

 private static boolean validBanks(World w,int cx,int z,int y,int start,int end){
  int left=cx*16+start-1,right=cx*16+end+1;
  for(int x:new int[]{left,right}){
   BlockPos bank=new BlockPos(x,y,z);
   if(w.getBlockState(bank).getMaterial()==Material.WATER||w.isAirBlock(bank))return false;
   if(w.getBlockState(bank.up()).getMaterial()!=Material.AIR)return false;
   if(w.getBiome(bank)!=DarkBiomes.BLACK_MARSH)return false;
  }
  for(int lx=start;lx<=end;lx++){
   int x=cx*16+lx;
   if(w.getBlockState(new BlockPos(x,y,z)).getMaterial()!=Material.WATER||w.getBiome(new BlockPos(x,y,z))!=DarkBiomes.BLACK_MARSH)return false;
  }
  return true;
 }

 private static void build(World w,int cx,int z,int y,int start,int end){
  for(int lx=start-1;lx<=end+1;lx++){
   int x=cx*16+lx;
   w.setBlockState(new BlockPos(x,y,z),Blocks.PLANKS.getDefaultState().withProperty(BlockPlanks.VARIANT, BlockPlanks.EnumType.SPRUCE),2);
   if(lx==start-1||lx==end+1){
    w.setBlockState(new BlockPos(x,y+1,z),Blocks.SPRUCE_FENCE.getDefaultState(),2);
   }else if(lx%2==0){
    w.setBlockState(new BlockPos(x,y+1,z-1),Blocks.SPRUCE_FENCE.getDefaultState(),2);
    w.setBlockState(new BlockPos(x,y+1,z+1),Blocks.SPRUCE_FENCE.getDefaultState(),2);
   }
  }
 }
}
