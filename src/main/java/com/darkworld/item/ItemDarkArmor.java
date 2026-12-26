package com.darkworld.item;

import com.darkworld.DarkBlades;
import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/** Dark Alloy armor with its own client texture path and authored repair material. */
public final class ItemDarkArmor extends ItemArmor {
    public ItemDarkArmor(ArmorMaterial material, EntityEquipmentSlot slot) {
        super(material, 0, slot);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        int layer = slot == EntityEquipmentSlot.LEGS ? 2 : 1;
        return DarkBlades.MODID + ":textures/models/armor/dark_alloy_layer_" + layer + ".png";
    }
}
