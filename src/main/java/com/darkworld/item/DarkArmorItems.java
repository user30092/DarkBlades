package com.darkworld.item;

import com.darkworld.DarkBlades;
import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** First complete equipment set made from the regional Dark Alloy. */
@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkArmorItems {
    public static final ItemArmor.ArmorMaterial MATERIAL = EnumHelper.addArmorMaterial(
            "DARK_ALLOY", "dark_alloy", 27, new int[] {2, 5, 6, 2},
            14, SoundEvents.ITEM_ARMOR_EQUIP_IRON, 1.0F)
            .setRepairItem(new ItemStack(DarkItems.DARK_ALLOY));

    public static final ItemArmor DARK_ALLOY_HELMET = armor("dark_alloy_helmet", EntityEquipmentSlot.HEAD);
    public static final ItemArmor DARK_ALLOY_CHESTPLATE = armor("dark_alloy_chestplate", EntityEquipmentSlot.CHEST);
    public static final ItemArmor DARK_ALLOY_LEGGINGS = armor("dark_alloy_leggings", EntityEquipmentSlot.LEGS);
    public static final ItemArmor DARK_ALLOY_BOOTS = armor("dark_alloy_boots", EntityEquipmentSlot.FEET);

    private DarkArmorItems() { }

    private static ItemArmor armor(String name, EntityEquipmentSlot slot) {
        return (ItemArmor) new ItemDarkArmor(MATERIAL, slot)
                .setCreativeTab(DarkCreativeTabs.CONTENT)
                .setRegistryName(DarkBlades.MODID, name)
                .setTranslationKey(DarkBlades.MODID + "." + name);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                DARK_ALLOY_HELMET, DARK_ALLOY_CHESTPLATE, DARK_ALLOY_LEGGINGS, DARK_ALLOY_BOOTS);
    }
}
