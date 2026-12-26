package com.darkworld.world;
import java.util.List;
import java.util.Random;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;

/**
 * Seed-based Voronoi region provider. Large contiguous regions replace the
 * default scattered biome pools while keeping biome queries deterministic.
 */
public final class DarkBiomeProvider extends BiomeProvider {
 private static final int REGION_SIZE=512;
 private static final Biome[] REGION_BIOMES={
  DarkBiomes.DEAD_FOREST,DarkBiomes.DEAD_FOREST,
  DarkBiomes.BLACK_MARSH,DarkBiomes.ASHEN_WASTES,
  DarkBiomes.FORGOTTEN_PLAINS,DarkBiomes.CURSED_MOUNTAINS,
  DarkBiomes.FROSTLANDS,DarkBiomes.ANCIENT_THICKET,
  DarkBiomes.ANCIENT_THICKET
 };
 private final long seed;
 public DarkBiomeProvider(World world){super(world.getWorldInfo());seed=world.getSeed();}
 @Override public Biome getBiome(BlockPos pos){return biomeAt(pos.getX(),pos.getZ());}
 @Override public Biome[] getBiomesForGeneration(Biome[] reuse,int x,int z,int width,int height){return fill(reuse,x,z,width,height);}
 @Override public Biome[] getBiomes(Biome[] reuse,int x,int z,int width,int height,boolean cacheFlag){return fill(reuse,x,z,width,height);}
 private Biome[] fill(Biome[] reuse,int x,int z,int width,int height){
  int size=width*height;if(reuse==null||reuse.length<size)reuse=new Biome[size];
  for(int dz=0;dz<height;dz++)for(int dx=0;dx<width;dx++)reuse[dx+dz*width]=biomeAt(x+dx,z+dz);
  return reuse;
 }
 private Biome biomeAt(int x,int z){
  int gx=Math.floorDiv(x,REGION_SIZE),gz=Math.floorDiv(z,REGION_SIZE);
  long best=Long.MAX_VALUE;int bestX=gx,bestZ=gz;
  for(int rz=gz-1;rz<=gz+1;rz++)for(int rx=gx-1;rx<=gx+1;rx++){
   long h=mix(seed^((long)rx*341873128712L)^((long)rz*132897987541L));
   int cx=rx*REGION_SIZE+128+(int)Math.floorMod(h,257L);
   int cz=rz*REGION_SIZE+128+(int)Math.floorMod(h>>>17,257L);
   long dx=(long)x-cx,dz=(long)z-cz,d=dx*dx+dz*dz;
   if(d<best){best=d;bestX=rx;bestZ=rz;}
  }
  long region=mix(seed^((long)bestX*341873128712L)^((long)bestZ*132897987541L)^0x5DEECE66DL);
  return REGION_BIOMES[(int)Math.floorMod(region,(long)REGION_BIOMES.length)];
 }
 private static long mix(long v){v=(v^(v>>>30))*0xBF58476D1CE4E5B9L;v=(v^(v>>>27))*0x94D049BB133111EBL;return v^(v>>>31);}
 @Override public boolean areBiomesViable(int x,int z,int radius,List<Biome> allowed){
  int step=Math.max(4,radius/8);
  for(int dz=-radius;dz<=radius;dz+=step)for(int dx=-radius;dx<=radius;dx+=step)if(!allowed.contains(biomeAt(x+dx,z+dz)))return false;
  return true;
 }
 @Override public BlockPos findBiomePosition(int x,int z,int range,List<Biome> allowed,Random random){
  BlockPos found=null;int seen=0;
  for(int dz=-range;dz<=range;dz+=4)for(int dx=-range;dx<=range;dx+=4)if(allowed.contains(biomeAt(x+dx,z+dz))&&random.nextInt(++seen)==0)found=new BlockPos(x+dx,0,z+dz);
  return found;
 }
}