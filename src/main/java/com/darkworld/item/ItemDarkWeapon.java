package com.darkworld.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemSword;

public final class ItemDarkWeapon extends ItemSword {
    private final float staminaCost;
    private final int recoveryTicks;

    public ItemDarkWeapon(ToolMaterial material, float staminaCost, int recoveryTicks) {
        super(material);
        this.staminaCost = Math.max(1.0F, staminaCost);
        this.recoveryTicks = Math.max(1, recoveryTicks);
        setCreativeTab(CreativeTabs.COMBAT);
    }
    public float getStaminaCost() { return staminaCost; }
    public int getRecoveryTicks() { return recoveryTicks; }
}
