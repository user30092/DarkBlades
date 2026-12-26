package com.darkworld.block;

import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.block.BlockBush;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import com.darkworld.block.DarkBlocks;

/** Low native undergrowth shared by DarkBlades forest, marsh and ashland regions. */
public final class BlockRootboundSprout extends BlockBush {
    public BlockRootboundSprout() {
        super();
        setHardness(0.0F);
        setSoundType(SoundType.PLANT);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() == DarkBlocks.DEAD_SOIL
                || state.getBlock() == DarkBlocks.MARSH_MUD
                || state.getBlock() == DarkBlocks.ROOTBOUND_SOIL
                || state.getBlock() == DarkBlocks.ASHSTONE
                || state.getBlock() == DarkBlocks.DARKSTONE
                || state.getBlock() == DarkBlocks.CORRUPTED_STONE
                || state.getBlock() == DarkBlocks.FROSTSTONE
                || state.getBlock() == DarkBlocks.MARSHSTONE;
    }
}
