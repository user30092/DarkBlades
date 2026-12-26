package com.darkworld.item;
import com.darkworld.DarkBlades;
import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=DarkBlades.MODID)
public final class DarkItems {
 public static final Item CLEANSING_TONIC=new ItemCleansingTonic().setRegistryName(DarkBlades.MODID,"cleansing_tonic").setTranslationKey(DarkBlades.MODID+".cleansing_tonic");
 public static final Item ASHEN_CORE=material("ashen_core",16);
 public static final Item ANCIENT_SEAL=material("ancient_seal",8);
 public static final Item WARD_CHARM=new ItemWardCharm().setRegistryName(DarkBlades.MODID,"ward_charm").setTranslationKey(DarkBlades.MODID+".ward_charm");
 public static final Item ASHEN_ORE_CHUNK=material("ashen_ore_chunk",32);
 public static final Item FROST_CRYSTAL=material("frost_crystal",16);
 public static final Item GLOOM_SHARD=material("gloom_shard",16);
 public static final Item DARK_ALLOY=material("dark_alloy",16);
 public static final Item SCAVENGER_MEAT=food("scavenger_meat",2,0.3F,true);
 public static final Item FIELD_RATION=food("field_ration",6,0.6F,false);
 public static final Item ROOTBOUND_FIBER=material("rootbound_fiber",64);
 public static final Item ROOTBOUND_SHAFT=material("rootbound_shaft",64);
 private DarkItems(){}
 private static Item food(String name,int hunger,float saturation,boolean meat){return new ItemFood(hunger,saturation,meat).setMaxStackSize(16).setCreativeTab(DarkCreativeTabs.CONTENT).setRegistryName(DarkBlades.MODID,name).setTranslationKey(DarkBlades.MODID+"."+name);}
 private static Item material(String name,int size){return new Item().setMaxStackSize(size).setCreativeTab(DarkCreativeTabs.CONTENT).setRegistryName(DarkBlades.MODID,name).setTranslationKey(DarkBlades.MODID+"."+name);}
 @SubscribeEvent public static void registerItems(RegistryEvent.Register<Item> e){e.getRegistry().registerAll(CLEANSING_TONIC,ASHEN_CORE,ANCIENT_SEAL,WARD_CHARM,ASHEN_ORE_CHUNK,FROST_CRYSTAL,GLOOM_SHARD,DARK_ALLOY,SCAVENGER_MEAT,FIELD_RATION,ROOTBOUND_FIBER,ROOTBOUND_SHAFT);}
}
