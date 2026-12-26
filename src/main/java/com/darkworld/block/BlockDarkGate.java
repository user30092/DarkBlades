package com.darkworld.block;

import com.darkworld.world.dimension.DarkRealmTeleporter;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/** Functional one-block gateway. Survival recipes and generated gate structures are authored separately. */
public final class BlockDarkGate extends Block {
    private final int targetDimension;

    public BlockDarkGate(int targetDimension) {
        super(Material.ROCK);
        this.targetDimension = targetDimension;
        setHardness(4.0F);
        setResistance(20.0F);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.DECORATIONS);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.DECORATIONS);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, net.minecraft.block.state.IBlockState state,
                                    EntityPlayer player, EnumHand hand, EnumFacing facing,
                                    float hitX, float hitY, float hitZ) {
        if (world.isRemote || !(player instanceof EntityPlayerMP)) return true;
        EntityPlayerMP serverPlayer = (EntityPlayerMP) player;
        int destinationDimension = serverPlayer.dimension == targetDimension ? 0 : targetDimension;
        WorldServer destination = serverPlayer.getServer().getWorld(destinationDimension);
        if (destination == null) return true;
        serverPlayer.changeDimension(destinationDimension, new DarkRealmTeleporter(destination));
        return true;
    }
}
