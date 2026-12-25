package com.darkworld.world.gen;
import java.util.Random;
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

/** Compact sealed crypt landmark for the colder and dead regions. */
public final class DarkCryptWorldGenerator implements IWorldGenerator {
 private static final ResourceLocation LOOT=new ResourceLocation("dark","chests/crypt");
 private static final IBlockState BRICK=Blocks.STONEBRICK.getDefaultState();
 private static final IBlockState MOSS=Blocks.MOSSY_COBBLESTONE.getDefaultState();
 @Override public void generate(Random r,int cx,int cz,World w,IChunkGenerator cg,IChunkProvider cp){
  if(w.isRemote||w.provider.getDimension()!=0||!DarkStructurePlacement.isCandidate(w,cx,cz,1))return;
  int x=cx*16+5+r.nextInt(6),z=cz*16+5+r.nextInt(6);
  BlockPos top=w.getHeight(new BlockPos(x,0,z));Biome biome=w.getBiome(top);
  if((biome!=DarkBiomes.DEAD_FOREST&&biome!=DarkBiomes.CURSED_MOUNTAINS)||r.nextInt(100)>=5)return;
  int y=top.getY();if(y<3||y>w.getActualHeight()-7)return;
  for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++){
   BlockPos p=w.getHeight(new BlockPos(x+dx,0,z+dz));
   if(Math.abs(p.getY()-y)>1||w.getBiome(p)!=biome)return;
   IBlockState ground=w.getBlockState(p.down());
   if(ground.getBlock()!=Blocks.GRASS&&ground.getBlock()!=Blocks.DIRT&&ground.getBlock()!=Blocks.STONE)return;
   for(int dy=0;dy<5;dy++)if(!w.isAirBlock(p.up(dy)))return;
  }
  for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)w.setBlockState(new BlockPos(x+dx,y-1,z+dz),BRICK,2);
  for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)if(Math.abs(dx)==2||Math.abs(dz)==2)w.setBlockState(new BlockPos(x+dx,y,z+dz),MOSS,2);
  for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)w.setBlockState(new BlockPos(x+dx,y+3,z+dz),BRICK,2);
  w.setBlockState(new BlockPos(x,y,z),Blocks.CHEST.getDefaultState(),2);
  TileEntity tile=w.getTileEntity(new BlockPos(x,y,z));
  if(tile instanceof TileEntityChest)((TileEntityChest)tile).setLootTable(LOOT,r.nextLong());
  w.setBlockState(new BlockPos(x,y+1,z-2),Blocks.IRON_BARS.getDefaultState(),2);
 }
}