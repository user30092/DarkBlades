package com.darkworld.world.gen;
import java.util.Random;
import com.darkworld.block.DarkBlocks;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.fml.common.IWorldGenerator;
public final class DarkNaturalWorldGenerator implements IWorldGenerator {
 private static final IBlockState LOG=Blocks.LOG.getDefaultState(),LEAVES=Blocks.LEAVES.getDefaultState().withProperty(BlockLeaves.DECAYABLE,false).withProperty(BlockLeaves.CHECK_DECAY,false);
 @Override public void generate(Random r,int cx,int cz,World w,IChunkGenerator cg,IChunkProvider cp){if(w.isRemote||w.provider.getDimension()!=0)return;for(int i=0;i<8;i++){int x=cx*16+r.nextInt(16)+8,z=cz*16+r.nextInt(16)+8;BlockPos p=w.getHeight(new BlockPos(x,0,z));Biome b=w.getBiome(p);if(b==DarkBiomes.DEAD_FOREST){if(r.nextInt(100)<48)tree(w,r,p,false,true);}else if(b==DarkBiomes.ANCIENT_THICKET){if(r.nextInt(100)<68)tree(w,r,p,true,false);}else if(b==DarkBiomes.BLACK_MARSH){if(r.nextInt(100)<24)tree(w,r,p,true,false);}else if(b==DarkBiomes.ASHEN_WASTES||b==DarkBiomes.CURSED_MOUNTAINS){if(r.nextInt(100)<22)boulder(w,r,p);}else if(b==DarkBiomes.FROSTLANDS){if(r.nextInt(100)<30)iceSpire(w,r,p);}else if(b==DarkBiomes.FORGOTTEN_PLAINS){if(r.nextInt(100)<45)grassTuft(w,r,p);}}}
 private static boolean tree(World w,Random r,BlockPos surface,boolean leafy,boolean dead){BlockPos g=surface.down();Block b=w.getBlockState(g).getBlock();if(g.getY()<1||g.getY()>w.getActualHeight()-8||(b!=Blocks.GRASS&&b!=Blocks.DIRT&&b!=Blocks.MYCELIUM&&b!=DarkBlocks.DEAD_SOIL&&b!=DarkBlocks.MARSH_MUD))return false;int h=dead?4+r.nextInt(3):5+r.nextInt(4);if(g.getY()+h+3>=w.getActualHeight())return false;for(int y=1;y<=h+2;y++)if(!replaceable(w,g.up(y)))return false;for(int y=1;y<=h;y++)w.setBlockState(g.up(y),LOG,2);for(int n=0;n<2;n++){int by=Math.max(2,h-1-n),dx=r.nextBoolean()?1:-1,dz=r.nextBoolean()?1:-1;BlockPos q=g.up(by);put(w,q.add(dx,0,0),LOG);put(w,q.add(dx,1,dz),LOG);if(leafy){put(w,q.add(dx,2,dz),LEAVES);put(w,q.add(dx+1,1,dz),LEAVES);put(w,q.add(dx-1,1,dz),LEAVES);}}if(leafy){BlockPos c=g.up(h);for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=0;dy<=2;dy++)if(Math.abs(dx)+Math.abs(dz)+dy<=4&&r.nextInt(100)<88)put(w,c.add(dx,dy,dz),LEAVES);}else for(int n=0;n<2;n++){BlockPos q=g.add(r.nextInt(7)-3,1,r.nextInt(7)-3);if(w.isAirBlock(q))w.setBlockState(q,Blocks.DEADBUSH.getDefaultState(),2);}return true;}
 private static void boulder(World w,Random r,BlockPos surface){BlockPos g=surface.down();Block b=w.getBlockState(g).getBlock();if(b!=Blocks.STONE&&b!=Blocks.GRASS&&b!=Blocks.DIRT&&b!=DarkBlocks.ASHSTONE&&b!=DarkBlocks.DARKSTONE)return;int rad=1+r.nextInt(2);IBlockState rock=b==DarkBlocks.ASHSTONE?DarkBlocks.ASHSTONE.getDefaultState():b==DarkBlocks.DARKSTONE?DarkBlocks.DARKSTONE.getDefaultState():(r.nextBoolean()?Blocks.MOSSY_COBBLESTONE.getDefaultState():Blocks.COBBLESTONE.getDefaultState());for(int dx=-rad;dx<=rad;dx++)for(int dz=-rad;dz<=rad;dz++)for(int dy=0;dy<=rad;dy++)if(dx*dx+dz*dz+dy*dy<=rad*rad+1){BlockPos q=g.up(dy+1).add(dx,0,dz);if(w.isAirBlock(q))w.setBlockState(q,rock,2);}}
 private static void iceSpire(World w,Random r,BlockPos surface){BlockPos g=surface.down();if(w.getBlockState(g).getBlock()!=DarkBlocks.FROSTSTONE&&w.getBlockState(g).getBlock()!=Blocks.SNOW&&w.getBlockState(g).getBlock()!=Blocks.PACKED_ICE)return;int h=2+r.nextInt(4);for(int y=0;y<h;y++){BlockPos p=surface.up(y);if(!w.isAirBlock(p))break;w.setBlockState(p,Blocks.PACKED_ICE.getDefaultState(),2);}}
 private static void grassTuft(World w,Random r,BlockPos surface){BlockPos g=surface.down();if(w.getBlockState(g).getBlock()==Blocks.GRASS&&w.isAirBlock(surface))w.setBlockState(surface,Blocks.TALLGRASS.getDefaultState(),2);}
 private static boolean replaceable(World w,BlockPos p){IBlockState s=w.getBlockState(p);return s.getMaterial()==Material.AIR||s.getBlock() instanceof BlockLeaves;}
 private static void put(World w,BlockPos p,IBlockState s){if(replaceable(w,p))w.setBlockState(p,s,2);}
}