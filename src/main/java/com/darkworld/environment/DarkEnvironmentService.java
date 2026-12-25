package com.darkworld.environment;

import com.darkworld.core.PlayerData;
import com.darkworld.core.WorldData;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.biome.Biome;

/**
 * Server-authoritative environmental exposure calculations.
 * Expensive world queries are deliberately performed once per second, not every tick.
 */
public final class DarkEnvironmentService {
    private DarkEnvironmentService() { }

    public static boolean tickPlayer(EntityPlayerMP player, PlayerData data) {
        if (player == null || data == null || player.world == null || player.world.isRemote) return false;
        Biome biome = player.world.getBiome(player.getPosition());
        float exposure = corruptionExposure(biome);
        WorldData worldData = WorldData.get(player.world);
        if (worldData != null) exposure += worldData.getGlobalCorruption() * 0.0005F;

        // Willpower slows accumulation but never makes an infected region completely harmless.
        float resistance = Math.min(0.75F, (float) data.getWillpower() * 0.0025F);
        exposure *= 1.0F - resistance;

        float before = data.getCorruption();
        if (exposure > 0.0F) {
            data.addCorruption(exposure);
        } else if (biome == DarkBiomes.FORGOTTEN_PLAINS || biome == DarkBiomes.ANCIENT_THICKET) {
            // Calmer regions slowly ease low-level exposure; cleansing still requires dedicated content.
            data.addCorruption(-0.0025F);
        }
        return Math.abs(before - data.getCorruption()) > 0.00001F;
    }

    private static float corruptionExposure(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return 0.018F;
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return 0.014F;
        if (biome == DarkBiomes.DEAD_FOREST) return 0.006F;
        if (biome == DarkBiomes.BLACK_MARSH) return 0.003F;
        return 0.0F;
    }
}
