package com.darkworld.block;

import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** Authored wood building block with the correct wood sound profile. */
public final class BlockRootboundPlanks extends Block {
    public BlockRootboundPlanks() {
        super(Material.WOOD);
        setHardness(1.5F);
        setResistance(3.0F);
        setHarvestLevel("axe", 0);
        setSoundType(SoundType.WOOD);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }
}
