package com.darkworld.block;

import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** Non-colliding cutout foliage for authored DarkBlades trees. */
public final class BlockRootboundLeaves extends Block {
    public BlockRootboundLeaves() {
        super(Material.LEAVES);
        setHardness(0.25F);
        setResistance(0.4F);
        setLightOpacity(1);
        setSoundType(SoundType.PLANT);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }
    @Override public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT_MIPPED; }
}
