package com.darkworld.item;

import com.darkworld.core.DarkCreativeTabs;
import com.darkworld.core.PlayerData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public final class ItemWardCharm extends Item {
    private static final float MANA_COST = 25.0F;
    private static final int COOLDOWN_TICKS = 200;
    public ItemWardCharm() { setMaxStackSize(1); setCreativeTab(DarkCreativeTabs.CONTENT); }
    @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack held = player.getHeldItem(hand);
        if (!player.hasCapability(PlayerData.CAPABILITY, null))
            return new ActionResult<ItemStack>(EnumActionResult.PASS, held);
        if (player.getCooldownTracker().hasCooldown(this))
            return new ActionResult<ItemStack>(EnumActionResult.PASS, held);
        if (!world.isRemote) {
            PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
            if (!data.consumeMana(MANA_COST)) {
                player.sendStatusMessage(new TextComponentTranslation("message.dark.magic.no_mana"), true);
                return new ActionResult<ItemStack>(EnumActionResult.FAIL, held);
            }
            player.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 100, 0, false, true));
            player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 60, 0, false, true));
            player.getCooldownTracker().setCooldown(this, COOLDOWN_TICKS);
            player.sendStatusMessage(new TextComponentTranslation("message.dark.magic.ward_raised"), true);
        }
        return new ActionResult<ItemStack>(EnumActionResult.SUCCESS, held);
    }
}
