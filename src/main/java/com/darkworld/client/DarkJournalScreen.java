package com.darkworld.client;

import com.darkworld.core.DarkFaction;
import com.darkworld.core.PlayerData;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;
import java.io.IOException;

/** Read-only Chronicle screen backed by server-synchronized player data. */
public final class DarkJournalScreen extends GuiScreen {
    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left=width/2-115, top=height/2-105;
        drawCenteredString(fontRenderer, TextFormatting.DARK_RED + I18n.format("gui.dark.journal.title"), width/2, top, 0xFFFFFF);
        if (mc.player != null && mc.player.hasCapability(PlayerData.CAPABILITY, null)) {
            PlayerData data=mc.player.getCapability(PlayerData.CAPABILITY, null);
            int y=top+24;
            drawString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.journal.quest"), left, y, 0xFFFFFF);
            y+=14;
            int state=data.getQuestState("ashen_remnants");
            String quest=state==0?"gui.dark.quest.ashen_remnants.not_started":state==1?"gui.dark.quest.ashen_remnants.active":"gui.dark.quest.ashen_remnants.complete";
            drawString(fontRenderer, I18n.format(quest), left, y, 0xDDDDDD);
            y+=28;
            drawString(fontRenderer, TextFormatting.GOLD + I18n.format("gui.dark.journal.factions"), left, y, 0xFFFFFF);
            y+=14;
            for (DarkFaction faction : DarkFaction.values()) {
                drawString(fontRenderer, I18n.format("faction.dark."+faction.getKey())+": "+data.getFactionReputation(faction), left, y, 0xDDDDDD);
                y+=12;
            }
        }
        drawCenteredString(fontRenderer, I18n.format("gui.dark.journal.close"), width/2, top+190, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode==1 || keyCode==mc.gameSettings.keyBindInventory.getKeyCode()) { mc.displayGuiScreen(null); return; }
        super.keyTyped(typedChar,keyCode);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
