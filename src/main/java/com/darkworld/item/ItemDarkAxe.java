package com.darkworld.item;

import net.minecraft.item.ItemAxe;

/** Public construction wrapper around Forge 1.12.2's protected axe constructor. */
public final class ItemDarkAxe extends ItemAxe {
    public ItemDarkAxe(ToolMaterial material, float damage, float speed) {
        super(material, damage, speed);
    }
}
