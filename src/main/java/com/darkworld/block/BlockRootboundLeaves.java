package com.darkworld.block;

import com.darkworld.core.DarkCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import java.util.Random;

/** Non-colliding cutout foliage with bounded natural decay after its trunk is removed. */
public final class BlockRootboundLeaves extends Block {
    public BlockRootboundLeaves() {
        super(Material.LEAVES);
        setHardness(0.25F);
        setResistance(0.4F);
        setLightOpacity(1);
        setTickRandomly(true);
        setSoundType(SoundType.PLANT);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }
    @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT_MIPPED; }

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || hasNearbyRootboundLog(world, pos)) return;
        world.destroyBlock(pos, true);
    }

    private static boolean hasNearbyRootboundLog(World world, BlockPos origin) {
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = -4; dy <= 4; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) > 6) continue;
                    if (world.getBlockState(origin.add(dx, dy, dz)).getBlock() == DarkBlocks.ROOTBOUND_LOG)
                        return true;
                }
            }
        }
        return false;
    }
}
