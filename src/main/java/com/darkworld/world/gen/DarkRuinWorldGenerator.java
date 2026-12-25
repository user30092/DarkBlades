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
public final class DarkRuinWorldGenerator implements IWorldGenerator {
 private static final IBlockState FLOOR=Blocks.STONEBRICK.getDefaultState(),WALL=Blocks.MOSSY_COBBLESTONE.getDefaultState(),PILLAR=Blocks.COBBLESTONE.getDefaultState(),ALTAR=Blocks.STONEBRICK.getDefaultState();
 private static final ResourceLocation RUIN_LOOT=new ResourceLocation("dark","chests/ruins");
 @Override public void generate(Random r,int cx,int cz,World w,IChunkGenerator cg,IChunkProvider cp){
  if(w.isRemote||w.provider.getDimension()!=0||!DarkStructurePlacement.isCandidate(w,cx,cz,0))return;
  int x=cx*16+3+r.nextInt(10),z=cz*16+3+r.nextInt(10);BlockPos surface=w.getHeight(new BlockPos(x,0,z));Biome biome=w.getBiome(surface);
  if((biome!=DarkBiomes.DEAD_FOREST&&biome!=DarkBiomes.FORGOTTEN_PLAINS&&biome!=DarkBiomes.ANCIENT_THICKET)||r.nextInt(100)>=9)return;
  int rad=3,y=surface.getY();if(y<2||y>w.getActualHeight()-8)return;
  for(int dx=-rad;dx<=rad;dx++)for(int dz=-rad;dz<=rad;dz++){BlockPos top=w.getHeight(new BlockPos(x+dx,0,z+dz));if(Math.abs(top.getY()-y)>1||w.getBiome(top)!=biome)return;IBlockState g=w.getBlockState(top.down());if(g.getBlock()!=Blocks.GRASS&&g.getBlock()!=Blocks.DIRT&&g.getBlock()!=Blocks.STONE)return;for(int dy=0;dy<5;dy++)if(!w.isAirBlock(top.up(dy)))return;}
  for(int dx=-rad;dx<=rad;dx++)for(int dz=-rad;dz<=rad;dz++)if(r.nextInt(100)<82)w.setBlockState(new BlockPos(x+dx,y-1,z+dz),FLOOR,2);
  w.setBlockState(new BlockPos(x,y,z),ALTAR,2);
  for(int ax:new int[]{-rad,rad})for(int az:new int[]{-rad,rad}){int h=2+r.nextInt(3);for(int dy=0;dy<h;dy++)w.setBlockState(new BlockPos(x+ax,y+dy,z+az),PILLAR,2);}
  for(int s=-rad+1;s<rad;s++){if(r.nextInt(100)<24)continue;wall(w,x+s,y,z-rad,r);wall(w,x+s,y,z+rad,r);if(r.nextBoolean())wall(w,x-rad,y,z+s,r);if(r.nextBoolean())wall(w,x+rad,y,z+s,r);}
  BlockPos chestPos=new BlockPos(x+1,y,z+1);
  w.setBlockState(chestPos,Blocks.CHEST.getDefaultState(),2);
  TileEntity tile=w.getTileEntity(chestPos);
  if(tile instanceof TileEntityChest)((TileEntityChest)tile).setLootTable(RUIN_LOOT,r.nextLong());
 }
 private static void wall(World w,int x,int y,int z,Random r){for(int dy=0;dy<=r.nextInt(3);dy++)w.setBlockState(new BlockPos(x,y+dy,z),WALL,2);}
}