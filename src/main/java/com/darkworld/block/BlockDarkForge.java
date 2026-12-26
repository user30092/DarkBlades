package com.darkworld.block;

import net.minecraft.block.BlockWorkbench;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.block.material.Material;

/**
 * A heavy, dedicated crafting station for DarkBlades equipment.
 * It deliberately reuses Minecraft's server-authoritative 3x3 crafting
 * container, so vanilla recipe matching and inventory transaction rules apply.
 */
public final class BlockDarkForge extends BlockWorkbench {
    public BlockDarkForge() {
        super();
        setHardness(4.0F);
        setResistance(12.0F);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(CreativeTabs.DECORATIONS);
    }
}
