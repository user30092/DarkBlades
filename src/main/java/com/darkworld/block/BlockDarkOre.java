package com.darkworld.block;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
/** Ore with explicit tool tier, Fortune quantity and mining experience. */
public final class BlockDarkOre extends Block {
 private final Item drop; private final int minLevel,minXp,maxXp;
 public BlockDarkOre(Item drop,int minLevel,int minXp,int maxXp,float hardness,float resistance){
  super(Material.ROCK);this.drop=drop;this.minLevel=minLevel;this.minXp=minXp;this.maxXp=maxXp;
  setHardness(hardness);setResistance(resistance);setHarvestLevel("pickaxe",minLevel);
 }
 @Override public Item getItemDropped(IBlockState state,Random random,int fortune){return drop;}
 @Override public int quantityDropped(IBlockState state,int fortune,Random random){return 1+(fortune>0?random.nextInt(fortune+1):0);}
 @Override public int getExpDrop(IBlockState state,IBlockAccess world,BlockPos pos,int fortune){
  return minXp==maxXp?minXp:minXp+RANDOM.nextInt(maxXp-minXp+1);
 }
 public int getMinimumHarvestLevel(){return minLevel;}
}