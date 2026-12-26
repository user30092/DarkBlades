package com.darkworld.item;

import com.darkworld.DarkBlades;
import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** First-stage authored tools, independent from vanilla wood/stone tool tiers. */
@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkToolItems {
    public static final Item.ToolMaterial ROOTBOUND_MATERIAL = EnumHelper.addToolMaterial(
            "DARK_ROOTBOUND", 1, 160, 2.5F, 0.0F, 7)
            .setRepairItem(new ItemStack(DarkItems.ROOTBOUND_FIBER));

    public static final ItemPickaxe ROOTBOUND_PICKAXE = (ItemPickaxe) new ItemPickaxe(ROOTBOUND_MATERIAL)
            .setCreativeTab(DarkCreativeTabs.CONTENT)
            .setRegistryName(DarkBlades.MODID, "rootbound_pickaxe")
            .setTranslationKey(DarkBlades.MODID + ".rootbound_pickaxe");
    public static final ItemAxe ROOTBOUND_AXE = (ItemAxe) new ItemAxe(ROOTBOUND_MATERIAL, 1.0F, -3.0F)
            .setCreativeTab(DarkCreativeTabs.CONTENT)
            .setRegistryName(DarkBlades.MODID, "rootbound_axe")
            .setTranslationKey(DarkBlades.MODID + ".rootbound_axe");
    public static final ItemSpade ROOTBOUND_SHOVEL = (ItemSpade) new ItemSpade(ROOTBOUND_MATERIAL)
            .setCreativeTab(DarkCreativeTabs.CONTENT)
            .setRegistryName(DarkBlades.MODID, "rootbound_shovel")
            .setTranslationKey(DarkBlades.MODID + ".rootbound_shovel");

    private DarkToolItems() { }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(ROOTBOUND_PICKAXE, ROOTBOUND_AXE, ROOTBOUND_SHOVEL);
    }
}
