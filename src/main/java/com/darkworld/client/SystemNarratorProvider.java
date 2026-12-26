package com.darkworld.client;

import com.darkworld.core.ModConfig;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.TextComponentString;

/**
 * Uses Minecraft 1.12.2's own narrator instead of bundling another TTS engine.
 * This class is client-only and must never be referenced from common/server code.
 */
public final class SystemNarratorProvider {
    private SystemNarratorProvider() {
    }

    public static void speak(String text) {
        if (!ModConfig.enableNpcNarration || text == null || text.trim().isEmpty()) {
            return;
        }

        try {
            NarratorChatListener narrator = NarratorChatListener.INSTANCE;
            if (narrator != null && narrator.isActive()) {
                narrator.say(ChatType.SYSTEM, new TextComponentString(text.trim()));
            }
        } catch (RuntimeException exception) {
            // Voice output is optional; a broken system speech backend must not break dialogue.
        } catch (LinkageError error) {
            // Some platforms may not have a working native text-to-speech backend.
        }
    }
}
