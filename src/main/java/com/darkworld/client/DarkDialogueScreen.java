package com.darkworld.client;

import com.darkworld.network.NetworkHandler;
import com.darkworld.core.ModConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Lightweight, non-pausing dialogue UI. The server owns choice availability and consequences. */
public final class DarkDialogueScreen extends GuiScreen {
    private final int npcId;
    private final String titleKey;
    private final String bodyKey;
    private final List<String> choiceKeys;
    private final List<String> choiceLabels = new ArrayList<String>();
    private boolean openingNarrated;

    public DarkDialogueScreen(int npcId, String titleKey, String bodyKey, List<String> choices) {
        this.npcId = npcId;
        this.titleKey = titleKey;
        this.bodyKey = bodyKey;
        this.choiceKeys = choices;
    }

    @Override public void initGui() {
        buttonList.clear();
        choiceLabels.clear();
        int widthBox = Math.min(300, width - 24);
        int left = (width - widthBox) / 2;
        int y = height / 2 + 5;
        for (int i = 0; i < choiceKeys.size(); i++) {
            String label = I18n.format(choiceKeys.get(i));
            choiceLabels.add(label);
            buttonList.add(new GuiButton(i, left, y + i * 25, widthBox, 20, label));
        }
        buttonList.add(new GuiButton(100, left, y + choiceKeys.size() * 25 + 8,
                widthBox, 20, I18n.format("gui.dark.dialogue.leave")));
        if (!openingNarrated) {
            SystemNarratorProvider.speak(I18n.format(titleKey) + ". " + I18n.format(bodyKey));
            openingNarrated = true;
        }
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (button.id == 100) {
            mc.displayGuiScreen(null);
            return;
        }
        if (button.id >= 0 && button.id < choiceKeys.size()) {
            NetworkHandler.sendDialogueChoice(npcId, button.id);
            mc.displayGuiScreen(null);
        }
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int boxWidth = Math.min(320, width - 16);
        int left = (width - boxWidth) / 2;
        int top = height / 2 - 105;
        drawRect(left, top, left + boxWidth, height / 2 + 1, 0xD0101018);
        drawCenteredString(fontRenderer, TextFormatting.GOLD + I18n.format(titleKey),
                width / 2, top + 12, 0xFFFFFF);
        List<String> lines = fontRenderer.listFormattedStringToWidth(I18n.format(bodyKey), boxWidth - 24);
        int y = top + 34;
        for (String line : lines) {
            drawString(fontRenderer, line, left + 12, y, 0xDDDDDD);
            y += 11;
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) { mc.displayGuiScreen(null); return; }
        super.keyTyped(typedChar, keyCode);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
