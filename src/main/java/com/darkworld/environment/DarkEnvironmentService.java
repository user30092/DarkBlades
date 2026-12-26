package com.darkworld.environment;

import com.darkworld.core.PlayerData;
import com.darkworld.core.WorldData;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.biome.Biome;

public final class DarkEnvironmentService {
    private DarkEnvironmentService() { }

    public static boolean tickPlayer(EntityPlayerMP player, PlayerData data) {
        if (player == null || data == null || player.world == null || player.world.isRemote) return false;
        Biome biome = player.world.getBiome(player.getPosition());
        float corruption = corruptionExposure(biome);
        WorldData worldData = WorldData.get(player.world);
        if (worldData != null) corruption += worldData.getGlobalCorruption() * 0.0005F;
        float resistance = Math.min(0.75F, (float) data.getWillpower() * 0.0025F);
        corruption *= 1.0F - resistance;
        float oldCorruption = data.getCorruption();
        if (corruption > 0.0F) data.addCorruption(corruption);
        else if (biome == DarkBiomes.FORGOTTEN_PLAINS || biome == DarkBiomes.ANCIENT_THICKET)
            data.addCorruption(-0.0025F);

        float ambient = calculateAmbient(player, biome);
        float oldStress = data.getThermalStress();
        if (ambient < -0.15F) data.addThermalStress(-(Math.abs(ambient) * 0.16F));
        else if (ambient > 0.85F) data.addThermalStress((ambient - 0.85F) * 0.16F);
        else data.addThermalStress(-Math.signum(oldStress) * Math.min(Math.abs(oldStress), 0.22F));
        applyConsequences(player, data);
        return Math.abs(oldCorruption - data.getCorruption()) > 0.00001F
            || Math.abs(oldStress - data.getThermalStress()) > 0.0001F;
    }

    private static void applyConsequences(EntityPlayerMP player, PlayerData data) {
        int tick = player.ticksExisted;
        float stress = data.getThermalStress();
        if (tick % 100 == 0) {
            if (stress <= -65.0F) {
                player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 120, 0, true, true));
                player.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, 120, 0, true, true));
            } else if (stress <= -35.0F) {
                player.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 100, 0, true, true));
            } else if (stress >= 70.0F) {
                player.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS, 120, 0, true, true));
            }
        }
        if (tick % 600 == 0) {
            if (stress <= -65.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.temperature.cold_severe"), true);
            else if (stress <= -35.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.temperature.cold_warning"), true);
            else if (stress >= 70.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.temperature.heat_severe"), true);
            else if (stress >= 40.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.temperature.heat_warning"), true);
            float corruption = data.getCorruption();
            if (corruption >= 80.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.corruption.critical"), true);
            else if (corruption >= 50.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.corruption.high"), true);
            else if (corruption >= 25.0F)
                player.sendStatusMessage(new TextComponentTranslation("message.dark.corruption.rising"), true);
        }
    }

    public static void cleanseCorruption(PlayerData data, float amount) {
        if (data == null || Float.isNaN(amount) || Float.isInfinite(amount) || amount <= 0.0F) return;
        data.addCorruption(-Math.min(100.0F, amount));
    }

    private static float calculateAmbient(EntityPlayerMP player, Biome biome) {
        BlockPos pos = player.getPosition();
        float ambient = (biome.getTemperature(pos) - 0.8F) * 1.35F;
        if (pos.getY() > 96) ambient -= Math.min(0.65F, (pos.getY() - 96) * 0.008F);
        if (pos.getY() < 48) ambient += Math.min(0.2F, (48 - pos.getY()) * 0.004F);
        if (!player.world.isDaytime()) ambient -= 0.18F;
        if (player.world.isRainingAt(pos)) ambient -= 0.12F;
        if (!player.world.canSeeSky(pos)) ambient += 0.12F;
        DarkWeatherType weather = DarkWeatherService.getWeather(player.world, biome);
        if (weather == DarkWeatherType.HEAVY_RAIN) ambient -= 0.18F;
        else if (weather == DarkWeatherType.SNOWSTORM) ambient -= 0.55F;
        else if (weather == DarkWeatherType.ASHFALL) ambient += 0.08F;
        boolean nearHeat = false;
        for (BlockPos check : BlockPos.getAllInBoxMutable(pos.add(-2, -1, -2), pos.add(2, 2, 2))) {
            IBlockState state = player.world.getBlockState(check);
            Block block = state.getBlock();
            if (block == Blocks.FIRE || block == Blocks.FLOWING_LAVA || block == Blocks.LAVA
                    || block instanceof BlockFire) { nearHeat = true; break; }
        }
        if (nearHeat) ambient += 0.65F;
        float insulation = 0.0F;
        for (ItemStack armor : player.getArmorInventoryList()) {
            if (!armor.isEmpty() && armor.getItem() instanceof ItemArmor) {
                ItemArmor item = (ItemArmor) armor.getItem();
                if (item.getArmorMaterial() == ItemArmor.ArmorMaterial.LEATHER) insulation += 0.055F;
                else insulation += 0.012F;
            }
        }
        ambient *= 1.0F - Math.min(0.25F, insulation);
        return Math.max(-2.0F, Math.min(2.0F, ambient));
    }
    private static float corruptionExposure(Biome biome) {
        if (biome == DarkBiomes.ASHEN_WASTES) return 0.018F;
        if (biome == DarkBiomes.CURSED_MOUNTAINS) return 0.014F;
        if (biome == DarkBiomes.DEAD_FOREST) return 0.006F;
        if (biome == DarkBiomes.BLACK_MARSH) return 0.003F;
        if (biome == DarkBiomes.ABYSSAL_REACH) return 0.032F;
        if (biome == DarkBiomes.ASHEN_LIMIT) return 0.022F;
        if (biome == DarkBiomes.FORGOTTEN_KINGDOM) return 0.008F;
        return 0.0F;
    }
}
