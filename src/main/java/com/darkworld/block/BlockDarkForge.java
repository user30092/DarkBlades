package com.darkworld.block;

import com.darkworld.core.DarkCreativeTabs;
import com.darkworld.item.DarkArmorItems;
import com.darkworld.item.DarkItems;
import com.darkworld.item.DarkToolItems;
import com.darkworld.item.ItemDarkWeapon;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/**
 * Dark Forge: familiar 3x3 crafting station plus a dedicated Dark Alloy repair action.
 * Repairing is server-authoritative and consumes one alloy only after validation.
 */
public final class BlockDarkForge extends BlockWorkbench {
    public BlockDarkForge() {
        super();
        setHardness(4.0F);
        setResistance(12.0F);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(DarkCreativeTabs.CONTENT);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand, EnumFacing side,
            float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem(hand);
        if (!isForgeEquipment(held)) {
            return super.onBlockActivated(world, pos, state, player, hand, side, hitX, hitY, hitZ);
        }
        if (held.isEmpty() || held.getItemDamage() <= 0 || held.getMaxDamage() <= 0) {
            if (world.isRemote) return true;
            player.sendStatusMessage(new TextComponentTranslation("message.dark.forge.not_damaged"), true);
            return true;
        }
        if (!hasAlloy(player)) {
            if (world.isRemote) return true;
            player.sendStatusMessage(new TextComponentTranslation("message.dark.forge.need_alloy"), true);
            return true;
        }
        if (!world.isRemote) {
            consumeAlloy(player);
            int repair = Math.max(1, held.getMaxDamage() / 4);
            held.setItemDamage(Math.max(0, held.getItemDamage() - repair));
            player.sendStatusMessage(new TextComponentTranslation("message.dark.forge.repaired"), true);
            world.playSound(null, pos, net.minecraft.init.SoundEvents.BLOCK_ANVIL_USE,
                    net.minecraft.util.SoundCategory.BLOCKS, 0.7F, 1.15F);
        }
        return true;
    }

    private static boolean isForgeEquipment(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.getItem() instanceof ItemDarkWeapon) return true;
        if (stack.getItem() == DarkToolItems.ROOTBOUND_PICKAXE
                || stack.getItem() == DarkToolItems.ROOTBOUND_AXE
                || stack.getItem() == DarkToolItems.ROOTBOUND_SHOVEL
                || stack.getItem() == DarkToolItems.ASHEN_PICKAXE
                || stack.getItem() == DarkToolItems.ASHEN_AXE
                || stack.getItem() == DarkToolItems.ASHEN_SHOVEL
                || stack.getItem() == DarkToolItems.DARK_ALLOY_PICKAXE
                || stack.getItem() == DarkToolItems.DARK_ALLOY_AXE
                || stack.getItem() == DarkToolItems.DARK_ALLOY_SHOVEL) return true;
        return stack.getItem() == DarkArmorItems.DARK_ALLOY_HELMET
                || stack.getItem() == DarkArmorItems.DARK_ALLOY_CHESTPLATE
                || stack.getItem() == DarkArmorItems.DARK_ALLOY_LEGGINGS
                || stack.getItem() == DarkArmorItems.DARK_ALLOY_BOOTS;
    }
    private static boolean hasAlloy(EntityPlayer player) {
        for (ItemStack stack : player.inventory.mainInventory)
            if (!stack.isEmpty() && stack.getItem() == DarkItems.DARK_ALLOY) return true;
        return false;
    }
    private static void consumeAlloy(EntityPlayer player) {
        for (ItemStack stack : player.inventory.mainInventory) {
            if (!stack.isEmpty() && stack.getItem() == DarkItems.DARK_ALLOY) {
                stack.shrink(1);
                return;
            }
        }
    }
}
