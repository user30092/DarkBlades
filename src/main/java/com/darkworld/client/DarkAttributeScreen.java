package com.darkworld.client;

import com.darkworld.core.PlayerAttribute;
import com.darkworld.core.PlayerData;
import com.darkworld.network.NetworkHandler;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import java.io.IOException;

/** Server-authoritative attribute allocation screen. */
public final class DarkAttributeScreen extends GuiScreen {
    private static final PlayerAttribute[] ATTRIBUTES = PlayerAttribute.values();
    private static final String[] KEYS = {
        "gui.dark.attributes.strength", "gui.dark.attributes.agility",
        "gui.dark.attributes.vitality", "gui.dark.attributes.intellect",
        "gui.dark.attributes.willpower"
    };

    @Override public void initGui() {
        buttonList.clear();
        int left = width / 2 - 105;
        int top = height / 2 - 82;
        for (int i = 0; i < ATTRIBUTES.length; i++) {
            buttonList.add(new GuiButton(i, left + 130, top + i * 25, 80, 20,
                    I18n.format("gui.dark.attributes.upgrade")));
        }
        buttonList.add(new GuiButton(10, width / 2 - 40, top + 140, 80, 20,
                I18n.format("gui.dark.journal.close")));
        refreshButtons();
    }

    private void refreshButtons() {
        PlayerData data = getData();
        for (int i = 0; i < ATTRIBUTES.length; i++) {
            GuiButton button = buttonList.get(i);
            button.enabled = data != null && data.getSkillPoints() > 0
                    && getValue(data, ATTRIBUTES[i]) < 1000.0D;
        }
    }

    private PlayerData getData() {
        if (mc.player == null || !mc.player.hasCapability(PlayerData.CAPABILITY, null)) return null;
        return mc.player.getCapability(PlayerData.CAPABILITY, null);
    }

    private static double getValue(PlayerData data, PlayerAttribute attribute) {
        switch (attribute) {
            case STRENGTH: return data.getStrength();
            case AGILITY: return data.getAgility();
            case VITALITY: return data.getVitality();
            case INTELLECT: return data.getIntellect();
            case WILLPOWER: return data.getWillpower();
            default: return 0.0D;
        }
    }

    @Override protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 10) { mc.displayGuiScreen(null); return; }
        if (button.id >= 0 && button.id < ATTRIBUTES.length)
            NetworkHandler.sendAttributeUpgrade(ATTRIBUTES[button.id]);
    }

    @Override public void updateScreen() { super.updateScreen(); refreshButtons(); }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left = width / 2 - 105;
        int top = height / 2 - 82;
        drawCenteredString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.attributes.title"),
                width / 2, top - 24, 0xFFFFFF);
        PlayerData data = getData();
        int points = data == null ? 0 : data.getSkillPoints();
        drawCenteredString(fontRenderer, I18n.format("gui.dark.attributes.points", points),
                width / 2, top - 9, 0xDDDDDD);
        for (int i = 0; i < ATTRIBUTES.length; i++) {
            String label = I18n.format(KEYS[i]) + ": " +
                    (data == null ? "—" : (int) getValue(data, ATTRIBUTES[i]));
            drawString(fontRenderer, label, left, top + 6 + i * 25, 0xFFFFFF);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) { mc.displayGuiScreen(null); return; }
        super.keyTyped(typedChar, keyCode);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}