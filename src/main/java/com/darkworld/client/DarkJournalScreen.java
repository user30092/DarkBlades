package com.darkworld.client;

import com.darkworld.core.DarkFaction;
import com.darkworld.core.PlayerData;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import java.io.IOException;

/** Read-only Chronicle screen backed by server-synchronized player data. */
public final class DarkJournalScreen extends GuiScreen {
    private static final String[] QUEST_IDS = { "last_rations", "tempered_edge", "ashen_remnants" };

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left = width / 2 - 145;
        int top = height / 2 - 120;
        drawCenteredString(fontRenderer, TextFormatting.DARK_RED + I18n.format("gui.dark.journal.title"),
                width / 2, top, 0xFFFFFF);
        if (mc.player != null && mc.player.hasCapability(PlayerData.CAPABILITY, null)) {
            PlayerData data = mc.player.getCapability(PlayerData.CAPABILITY, null);
            int y = top + 22;
            drawString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.journal.quest"),
                    left, y, 0xFFFFFF);
            y += 14;
            for (String questId : QUEST_IDS) {
                int state = data.getQuestState(questId);
                String status = state == 0 ? "not_started" : state == 1 ? "active" : "complete";
                drawString(fontRenderer, I18n.format("gui.dark.quest." + questId + "." + status),
                        left, y, state == 2 ? 0x88CC88 : 0xDDDDDD);
                y += 20;
            }
            y += 5;
            drawString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.journal.factions"),
                    left, y, 0xFFFFFF);
            y += 14;
            for (DarkFaction faction : DarkFaction.values()) {
                drawString(fontRenderer, I18n.format("faction.dark." + faction.getKey()) + ": "
                        + data.getFactionReputation(faction), left, y, 0xDDDDDD);
                y += 12;
            }
        }
        drawCenteredString(fontRenderer, I18n.format("gui.dark.journal.close"),
                width / 2, top + 220, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1 || keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
