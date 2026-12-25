package com.darkworld.item;

import com.darkworld.core.PlayerData;
import com.darkworld.environment.DarkEnvironmentService;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public final class ItemCleansingTonic extends Item {
    public ItemCleansingTonic() {
        setMaxStackSize(16);
        setCreativeTab(CreativeTabs.BREWING);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (!player.hasCapability(PlayerData.CAPABILITY, null))
            return new ActionResult<ItemStack>(EnumActionResult.PASS, held);
        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        if (data.getCorruption() <= 0.0F)
            return new ActionResult<ItemStack>(EnumActionResult.PASS, held);

        if (!world.isRemote) {
            DarkEnvironmentService.cleanseCorruption(data, 35.0F);
            if (!player.capabilities.isCreativeMode) {
                held.shrink(1);
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if (!player.inventory.addItemStackToInventory(bottle))
                    player.dropItem(bottle, false);
            }
            player.sendStatusMessage(new TextComponentTranslation("message.dark.corruption.cleansed"), true);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, held);
    }
}
