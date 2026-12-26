package com.darkworld.item;

import com.darkworld.DarkBlades;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkItems {
    public static final Item CLEANSING_TONIC = new ItemCleansingTonic()
            .setRegistryName(DarkBlades.MODID, "cleansing_tonic")
            .setUnlocalizedName(DarkBlades.MODID + ".cleansing_tonic");
    public static final Item ASHEN_CORE = new Item().setMaxStackSize(16).setCreativeTab(CreativeTabs.MATERIALS)
            .setRegistryName(DarkBlades.MODID, "ashen_core")
            .setUnlocalizedName(DarkBlades.MODID + ".ashen_core");
    public static final Item ANCIENT_SEAL = new Item().setMaxStackSize(8).setCreativeTab(CreativeTabs.MATERIALS)
            .setRegistryName(DarkBlades.MODID, "ancient_seal")
            .setUnlocalizedName(DarkBlades.MODID + ".ancient_seal");
    public static final Item WARD_CHARM = new ItemWardCharm()
            .setRegistryName(DarkBlades.MODID, "ward_charm")
            .setUnlocalizedName(DarkBlades.MODID + ".ward_charm");
    private DarkItems() { }
    @SubscribeEvent public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(CLEANSING_TONIC, ASHEN_CORE, ANCIENT_SEAL, WARD_CHARM);
    }
}