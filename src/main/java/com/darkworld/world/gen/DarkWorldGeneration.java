package com.darkworld.world.gen;

import net.minecraftforge.fml.common.registry.GameRegistry;

/** Registration point for all deterministic DarkBlades world-generation passes. */
public final class DarkWorldGeneration {
    private static boolean registered;

    private DarkWorldGeneration() { }

    public static void register() {
        if (registered) return;
        GameRegistry.registerWorldGenerator(new DarkNaturalWorldGenerator(), 20);
        GameRegistry.registerWorldGenerator(new DarkRuinWorldGenerator(), 30);
        registered = true;
    }
}
