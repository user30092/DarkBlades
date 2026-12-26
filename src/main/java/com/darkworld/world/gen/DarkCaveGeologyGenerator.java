package com.darkworld.world.gen;
import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;import net.minecraft.init.Blocks;import net.minecraft.util.math.BlockPos;import net.minecraft.world.World;import net.minecraft.world.biome.Biome;import net.minecraft.world.gen.IChunkGenerator;import net.minecraft.world.chunk.IChunkProvider;import net.minecraftforge.fml.common.IWorldGenerator;
/** Seeded biome geology and sparse resource veins, confined to their generating chunk. */
public final class DarkCaveGeologyGenerator implements IWorldGenerator{
 private static final int MIN_Y=8,MAX_Y=52;
 @Override public void generate(Random random,int chunkX,int chunkZ,World world,IChunkGenerator generator,IChunkProvider provider){
  if(world.isRemote||world.provider.getDimension()!=0)return;int limit=Math.min(MAX_Y,world.getActualHeight()-8);if(limit<=MIN_Y)return;
  for(int i=0;i<7;i++){BlockPos p=new BlockPos(chunkX*16+1+random.nextInt(14),MIN_Y+random.nextInt(limit-MIN_Y),chunkZ*16+1+random.nextInt(14));Biome b=world.getBiome(p);Block rock=geologyFor(b);if(rock!=null&&world.getBlockState(p).getBlock()==Blocks.STONE)replace(world,random,chunkX,chunkZ,p,rock,1+random.nextInt(2),b);}
  for(int i=0;i<3;i++){int y=10+random.nextInt(Math.max(1,Math.min(38,limit)-10));BlockPos p=new BlockPos(chunkX*16+1+random.nextInt(14),y,chunkZ*16+1+random.nextInt(14));Biome b=world.getBiome(p);Block ore=oreFor(b,y,random);if(ore!=null&&world.getBlockState(p).getBlock()==Blocks.STONE)replace(world,random,chunkX,chunkZ,p,ore,1+random.nextInt(2),b);}
 }
 private static void replace(World w,Random r,int cx,int cz,BlockPos c,Block block,int radius,Biome biome){
  for(int x=-radius;x<=radius;x++)for(int y=-radius;y<=radius;y++)for(int z=-radius;z<=radius;z++){if(x*x+y*y+z*z>radius*radius+r.nextInt(2))continue;BlockPos p=c.add(x,y,z);if((p.getX()>>4)!=cx||(p.getZ()>>4)!=cz)continue;if(p.getY()>=MIN_Y&&p.getY()<w.getActualHeight()-1&&w.getBlockState(p).getBlock()==Blocks.STONE&&w.getBiome(p)==biome)w.setBlockState(p,block.getDefaultState(),2);}
 }
 private static Block geologyFor(Biome b){if(b==DarkBiomes.ASHEN_WASTES)return DarkBlocks.ASHSTONE;if(b==DarkBiomes.CURSED_MOUNTAINS||b==DarkBiomes.DEAD_FOREST)return DarkBlocks.DARKSTONE;if(b==DarkBiomes.FROSTLANDS)return DarkBlocks.FROSTSTONE;if(b==DarkBiomes.BLACK_MARSH)return DarkBlocks.MARSHSTONE;return null;}
 private static Block oreFor(Biome b,int y,Random r){if(b==DarkBiomes.ASHEN_WASTES&&y>=12&&y<=48&&r.nextInt(100)<65)return DarkBlocks.ASHEN_ORE;if(b==DarkBiomes.FROSTLANDS&&y>=10&&y<=34&&r.nextInt(100)<55)return DarkBlocks.FROST_CRYSTAL_ORE;if(b==DarkBiomes.CURSED_MOUNTAINS&&y>=8&&y<=24&&r.nextInt(100)<35)return DarkBlocks.GLOOM_ORE;return null;}
}