package com.darkworld.item;
import com.darkworld.DarkBlades;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=DarkBlades.MODID)
public final class DarkItems {
 public static final Item CLEANSING_TONIC=new ItemCleansingTonic().setRegistryName(DarkBlades.MODID,"cleansing_tonic").setUnlocalizedName(DarkBlades.MODID+".cleansing_tonic");
 public static final Item ASHEN_CORE=material("ashen_core",16);
 public static final Item ANCIENT_SEAL=material("ancient_seal",8);
 public static final Item WARD_CHARM=new ItemWardCharm().setRegistryName(DarkBlades.MODID,"ward_charm").setUnlocalizedName(DarkBlades.MODID+".ward_charm");
 public static final Item ASHEN_ORE_CHUNK=material("ashen_ore_chunk",32);
 public static final Item FROST_CRYSTAL=material("frost_crystal",16);
 public static final Item GLOOM_SHARD=material("gloom_shard",16);
 public static final Item DARK_ALLOY=material("dark_alloy",16);
 private DarkItems(){}
 private static Item material(String name,int size){return new Item().setMaxStackSize(size).setCreativeTab(CreativeTabs.MATERIALS).setRegistryName(DarkBlades.MODID,name).setUnlocalizedName(DarkBlades.MODID+"."+name);}
 @SubscribeEvent public static void registerItems(RegistryEvent.Register<Item> e){e.getRegistry().registerAll(CLEANSING_TONIC,ASHEN_CORE,ANCIENT_SEAL,WARD_CHARM,ASHEN_ORE_CHUNK,FROST_CRYSTAL,GLOOM_SHARD,DARK_ALLOY);}
}