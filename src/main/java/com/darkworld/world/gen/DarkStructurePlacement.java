package com.darkworld.world.gen;

import net.minecraft.world.World;

/**
 * Deterministic spacing arbitration shared by major landmark generators.
 * A chunk must be a local minimum in a 3x3 neighborhood and win one stable
 * structure slot. This prevents independent generators stacking landmarks.
 */
public final class DarkStructurePlacement {
 private DarkStructurePlacement(){}
 public static boolean isCandidate(World world,int chunkX,int chunkZ,int slot){
  if(slot<0||slot>4)return false;
  long own=score(world.getSeed(),chunkX,chunkZ);
  for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){
   if(dx==0&&dz==0)continue;
   long neighbor=score(world.getSeed(),chunkX+dx,chunkZ+dz);
   if(Long.compareUnsigned(neighbor,own)<0)return false;
  }
  return (int)Long.remainderUnsigned(mix(own^0x6A09E667F3BCC909L),5L)==slot;
 }
 private static long score(long seed,int x,int z){
  return mix(seed^((long)x*341873128712L)^((long)z*132897987541L)^0x9E3779B97F4A7C15L);
 }
 private static long mix(long value){
  value=(value^(value>>>30))*0xBF58476D1CE4E5B9L;
  value=(value^(value>>>27))*0x94D049BB133111EBL;
  return value^(value>>>31);
 }
}
