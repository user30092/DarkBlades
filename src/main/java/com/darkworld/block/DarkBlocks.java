package com.darkworld.block;
import com.darkworld.DarkBlades;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=DarkBlades.MODID)
public final class DarkBlocks {
 public static final Block DEAD_SOIL=make("dead_soil",Material.GROUND,.6F,2F), MARSH_MUD=make("marsh_mud",Material.GROUND,.5F,1.5F), ASHSTONE=make("ashstone",Material.ROCK,1.8F,8F), FROSTSTONE=make("froststone",Material.ROCK,2F,9F), DARKSTONE=make("darkstone",Material.ROCK,3F,18F);
 private DarkBlocks(){}
 private static Block make(String n,Material m,float h,float r){return new Block(m).setRegistryName(DarkBlades.MODID,n).setUnlocalizedName(DarkBlades.MODID+"."+n).setHardness(h).setResistance(r).setCreativeTab(CreativeTabs.BUILDING_BLOCKS);}
 @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e){e.getRegistry().registerAll(DEAD_SOIL,MARSH_MUD,ASHSTONE,FROSTSTONE,DARKSTONE);}
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> e){e.getRegistry().registerAll(new ItemBlock(DEAD_SOIL).setRegistryName(DEAD_SOIL.getRegistryName()),new ItemBlock(MARSH_MUD).setRegistryName(MARSH_MUD.getRegistryName()),new ItemBlock(ASHSTONE).setRegistryName(ASHSTONE.getRegistryName()),new ItemBlock(FROSTSTONE).setRegistryName(FROSTSTONE.getRegistryName()),new ItemBlock(DARKSTONE).setRegistryName(DARKSTONE.getRegistryName()));}
}