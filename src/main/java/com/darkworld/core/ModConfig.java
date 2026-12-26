package com.darkworld.core;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

public final class ModConfig {
    private static Configuration configuration;

    public static boolean enableDebugLogging = false;
    public static boolean enableNpcNarration = true;
    public static float corruptionMultiplier = 1.0F;

    private ModConfig() {
    }

    public static void load(File file) {
        configuration = new Configuration(file);
        sync();
    }

    public static void sync() {
        enableDebugLogging = configuration.getBoolean(
            "debugLogging", Configuration.CATEGORY_GENERAL, false,
            "Enable verbose DarkBlades diagnostic logging."
        );
        corruptionMultiplier = (float) configuration.get(
            Configuration.CATEGORY_GENERAL, "corruptionMultiplier", 1.0D,
            "Global multiplier for future corruption gain calculations.", 0.0D, 10.0D
        ).getDouble();
        enableNpcNarration = configuration.getBoolean(
            "enableNpcNarration", Configuration.CATEGORY_GENERAL, true,
            "Allow NPC dialogue to use Minecraft's built-in narrator when it is enabled."
        );
        if (configuration.hasChanged()) {
            configuration.save();
        }
    }
}
