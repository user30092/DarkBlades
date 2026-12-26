package com.darkworld.block;

import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** Harvestable, authored trunk material used by DarkBlades forests. */
public final class BlockRootboundLog extends Block {
    public BlockRootboundLog() {
        super(Material.WOOD);
        setHardness(2.2F);
        setResistance(3.0F);
        setHarvestLevel("axe", 0);
        setSoundType(SoundType.WOOD);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }
}
