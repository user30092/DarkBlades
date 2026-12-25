package com.darkworld.client;

import com.darkworld.core.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Lightweight client-only survival HUD. Values come from server-synchronized PlayerData. */
@SideOnly(Side.CLIENT)
public final class DarkHudOverlay {
    private static final int BAR_WIDTH = 92;
    private static final int BAR_HEIGHT = 5;

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null || mc.gameSettings.hideGUI
                || !player.hasCapability(PlayerData.CAPABILITY, null)) return;

        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
        int x = 8;
        int y = event.getResolution().getScaledHeight() - 34;
        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        drawBar(x, y, data.getStamina(), data.getMaxStamina(), 0xFFB88A35);
        drawBar(x, y + 9, data.getMana(), data.getMaxMana(), 0xFF4779C8);
        drawBar(x, y + 18, data.getCorruption(), 100.0F, 0xFF873E9A);
        GlStateManager.enableTexture2D();
        mc.fontRenderer.drawStringWithShadow(I18n.format("hud.dark.stamina"), x + BAR_WIDTH + 5, y - 1, 0xFFE7DCC8);
        mc.fontRenderer.drawStringWithShadow(I18n.format("hud.dark.mana"), x + BAR_WIDTH + 5, y + 8, 0xFFE7DCC8);
        mc.fontRenderer.drawStringWithShadow(I18n.format("hud.dark.corruption"), x + BAR_WIDTH + 5, y + 17, 0xFFE7DCC8);
        GlStateManager.popMatrix();
    }

    private static void drawBar(int x, int y, float value, float maximum, int color) {
        float ratio = maximum <= 0.0F ? 0.0F : Math.max(0.0F, Math.min(1.0F, value / maximum));
        Gui.drawRect(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0xB0201C1A);
        Gui.drawRect(x, y, x + Math.round(BAR_WIDTH * ratio), y + BAR_HEIGHT, color);
    }
}
