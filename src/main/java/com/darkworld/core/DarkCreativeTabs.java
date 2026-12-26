package com.darkworld.core;

import com.darkworld.DarkBlades;
import com.darkworld.item.DarkWeaponItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

/**
 * Single authored catalogue for DarkBlades content.
 *
 * The vanilla player inventory and inventory GUI remain untouched; this tab only
 * keeps the mod's creative catalogue independent from vanilla category tabs.
 */
public final class DarkCreativeTabs {
    public static final CreativeTabs CONTENT = new CreativeTabs(DarkBlades.MODID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(DarkWeaponItems.RUSTED_SWORD);
        }
    };

    private DarkCreativeTabs() { }
}
