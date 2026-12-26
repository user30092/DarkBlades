package com.darkworld.client;

import com.darkworld.core.DarkFaction;
import com.darkworld.core.DarkFactionStanding;
import com.darkworld.core.DarkFactionRelations;
import com.darkworld.core.PlayerData;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import java.io.IOException;

/** Read-only Chronicle screen backed by server-synchronized player data. */
public final class DarkJournalScreen extends GuiScreen {
    private static final String[] QUEST_IDS = { "last_rations", "tempered_edge", "ashen_remnants", "void_pilgrimage", "oath_of_stone" };

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left = width / 2 - 145;
        int top = height / 2 - 145;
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
                boolean multiStage = "void_pilgrimage".equals(questId) || "oath_of_stone".equals(questId);
                String status = state == 0 ? "not_started" : state == 1 ? "active"
                        : multiStage && state == 2 ? "stage_two" : "complete";
                drawString(fontRenderer, I18n.format("gui.dark.quest." + questId + "." + status),
                        left, y, (multiStage ? state == 3 : state == 2) ? 0x88CC88 : 0xDDDDDD);
                y += 17;
            }
            y += 5;
            drawString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.journal.factions"),
                    left, y, 0xFFFFFF);
            y += 14;
            for (DarkFaction faction : DarkFaction.values()) {
                int reputation = data.getFactionReputation(faction);
                DarkFactionStanding standing = DarkFactionRelations.getEffectiveStanding(data, faction);
                String label = I18n.format("faction.dark." + faction.getKey()) + ": " + reputation
                        + " — " + I18n.format("faction.standing." + standing.getKey());
                drawString(fontRenderer, label, left, y, colorForStanding(standing));
                y += 12;
            }
        }
        drawCenteredString(fontRenderer, I18n.format("gui.dark.journal.close"),
                width / 2, top + 270, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private int colorForStanding(DarkFactionStanding standing) {
        switch (standing) {
            case HOSTILE: return 0xCC5555;
            case UNFRIENDLY: return 0xCC9955;
            case FRIENDLY: return 0x88CC88;
            case ALLIED: return 0x55DDDD;
            default: return 0xDDDDDD;
        }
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
