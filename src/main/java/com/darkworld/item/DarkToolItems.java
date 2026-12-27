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

/** Authored gathering tiers; Rootbound unlocks the first ore, Ashen unlocks deep regional ore. */
@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkToolItems {
    public static final Item.ToolMaterial ROOTBOUND_MATERIAL = EnumHelper.addToolMaterial(
            "DARK_ROOTBOUND", 1, 160, 2.5F, 0.0F, 7)
            .setRepairItem(new ItemStack(DarkItems.ROOTBOUND_FIBER));
    public static final Item.ToolMaterial ASHEN_MATERIAL = EnumHelper.addToolMaterial(
            "DARK_ASHEN", 2, 350, 4.0F, 0.5F, 10)
            .setRepairItem(new ItemStack(DarkItems.ASHEN_ORE_CHUNK));

    public static final Item.ToolMaterial DARK_ALLOY_MATERIAL = EnumHelper.addToolMaterial(
            "DARK_ALLOY_TOOL", 3, 900, 7.5F, 2.0F, 14)
            .setRepairItem(new ItemStack(DarkItems.DARK_ALLOY));

    public static final ItemPickaxe ROOTBOUND_PICKAXE = pickaxe("rootbound_pickaxe", ROOTBOUND_MATERIAL);
    public static final ItemAxe ROOTBOUND_AXE = axe("rootbound_axe", ROOTBOUND_MATERIAL, 1.0F);
    public static final ItemSpade ROOTBOUND_SHOVEL = shovel("rootbound_shovel", ROOTBOUND_MATERIAL);
    public static final ItemPickaxe ASHEN_PICKAXE = pickaxe("ashen_pickaxe", ASHEN_MATERIAL);
    public static final ItemAxe ASHEN_AXE = axe("ashen_axe", ASHEN_MATERIAL, 2.0F);
    public static final ItemSpade ASHEN_SHOVEL = shovel("ashen_shovel", ASHEN_MATERIAL);

    public static final ItemPickaxe DARK_ALLOY_PICKAXE = pickaxe("dark_alloy_pickaxe", DARK_ALLOY_MATERIAL);
    public static final ItemAxe DARK_ALLOY_AXE = axe("dark_alloy_axe", DARK_ALLOY_MATERIAL, 3.0F);
    public static final ItemSpade DARK_ALLOY_SHOVEL = shovel("dark_alloy_shovel", DARK_ALLOY_MATERIAL);

    private DarkToolItems() { }

    private static ItemPickaxe pickaxe(String name, Item.ToolMaterial material) {
        return (ItemPickaxe) new ItemDarkPickaxe(material).setCreativeTab(DarkCreativeTabs.CONTENT)
                .setRegistryName(DarkBlades.MODID, name).setTranslationKey(DarkBlades.MODID + "." + name);
    }

    private static ItemAxe axe(String name, Item.ToolMaterial material, float damage) {
        return (ItemAxe) new ItemDarkAxe(material, damage, -3.0F).setCreativeTab(DarkCreativeTabs.CONTENT)
                .setRegistryName(DarkBlades.MODID, name).setTranslationKey(DarkBlades.MODID + "." + name);
    }

    private static ItemSpade shovel(String name, Item.ToolMaterial material) {
        return (ItemSpade) new ItemDarkSpade(material).setCreativeTab(DarkCreativeTabs.CONTENT)
                .setRegistryName(DarkBlades.MODID, name).setTranslationKey(DarkBlades.MODID + "." + name);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                ROOTBOUND_PICKAXE, ROOTBOUND_AXE, ROOTBOUND_SHOVEL,
                ASHEN_PICKAXE, ASHEN_AXE, ASHEN_SHOVEL,
                DARK_ALLOY_PICKAXE, DARK_ALLOY_AXE, DARK_ALLOY_SHOVEL);
    }
}
