package com.darkworld.world.gen;

import net.minecraftforge.fml.common.registry.GameRegistry;

/** Central, idempotent registration for world-generation passes. */
public final class DarkWorldGeneration {
    private static boolean registered;
    private DarkWorldGeneration() { }

    public static void register() {
        if (registered) return;
        GameRegistry.registerWorldGenerator(new TallTerrainGenerator(), 0);
        GameRegistry.registerWorldGenerator(new DarkSurfaceStrataGenerator(), 5);
        GameRegistry.registerWorldGenerator(new DarkBiomeTransitionGenerator(), 10);
        GameRegistry.registerWorldGenerator(new DarkCaveGeologyGenerator(), 15);
        GameRegistry.registerWorldGenerator(new DarkCaveFormationWorldGenerator(), 17);
        GameRegistry.registerWorldGenerator(new DarkNaturalWorldGenerator(), 20);
        GameRegistry.registerWorldGenerator(new DarkVegetationWorldGenerator(), 25);
        GameRegistry.registerWorldGenerator(new DarkGroundCoverWorldGenerator(), 26);
        GameRegistry.registerWorldGenerator(new DarkFallenTimberWorldGenerator(), 27);
        GameRegistry.registerWorldGenerator(new DarkRuinWorldGenerator(), 30);
        GameRegistry.registerWorldGenerator(new DarkCryptWorldGenerator(), 40);
        GameRegistry.registerWorldGenerator(new DarkRoadWorldGenerator(), 50);
        GameRegistry.registerWorldGenerator(new DarkSettlementWorldGenerator(), 60);
        GameRegistry.registerWorldGenerator(new DarkLandmarkWorldGenerator(), 70);
        GameRegistry.registerWorldGenerator(new DarkBridgeWorldGenerator(), 80);
        GameRegistry.registerWorldGenerator(new DarkFortressWorldGenerator(), 90);
        GameRegistry.registerWorldGenerator(new DarkTrialGroundWorldGenerator(), 100);
        GameRegistry.registerWorldGenerator(new DarkRealmWorldGenerator(), 110);
        registered = true;
    }
}
