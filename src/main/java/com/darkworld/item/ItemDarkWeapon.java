package com.darkworld.item;

import com.darkworld.core.PlayerData;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumAction;
import net.minecraft.world.World;

public final class ItemDarkWeapon extends ItemSword {
    private final float staminaCost;
    private final int recoveryTicks;
    private final float guardEfficiency;

    public ItemDarkWeapon(ToolMaterial material, float staminaCost, int recoveryTicks, float guardEfficiency) {
        super(material);
        this.staminaCost = Math.max(1.0F, staminaCost);
        this.recoveryTicks = Math.max(1, recoveryTicks);
        this.guardEfficiency = Math.max(0.1F, Math.min(0.8F, guardEfficiency));
        setCreativeTab(CreativeTabs.COMBAT);
    }

    public float getStaminaCost() { return staminaCost; }
    public int getRecoveryTicks() { return recoveryTicks; }
    public float getGuardEfficiency() { return guardEfficiency; }

    /** Right-click raises the weapon into a stamina-consuming guard. */
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        player.setActiveHand(hand);
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.BLOCK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    /** Guard upkeep is paid every half-second; failure immediately lowers the guard. */
    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase entity, int count) {
        if (entity.world.isRemote || !(entity instanceof EntityPlayer)) return;
        int elapsed = getMaxItemUseDuration(stack) - count;
        if (elapsed > 0 && elapsed % 10 == 0) {
            EntityPlayer player = (EntityPlayer) entity;
            if (!player.hasCapability(PlayerData.CAPABILITY, null)
                    || !player.getCapability(PlayerData.CAPABILITY, null).consumeStamina(1.25F)) {
                player.resetActiveHand();
            }
        }
    }
}
