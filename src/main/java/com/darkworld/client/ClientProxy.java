package com.darkworld.client;

import com.darkworld.core.CommonProxy;
import java.util.List;
import com.darkworld.core.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientProxy extends CommonProxy {
    private static final String[] QUEST_IDS = { "last_rations", "tempered_edge", "ashen_remnants", "void_pilgrimage", "oath_of_stone" };

    @Override public void init() {
        DarkEntityRenderers.register();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DarkHudOverlay());
        DarkClientInput.register();
    }

    @Override public void handleDialogueOpen(final int npcId, final String title, final String body, final List<String> choices) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                Minecraft.getMinecraft().displayGuiScreen(new DarkDialogueScreen(npcId, title, body, choices));
            }
        });
    }

    @Override public void handleWeatherSync(final int weatherOrdinal) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() { DarkClientWeather.set(weatherOrdinal); }
        });
    }

    @Override public void handlePlayerDataSync(final double strength, final double agility, final double vitality,
        final double intellect, final double willpower, final float corruption, final float thermalStress,
        final float stamina, final float mana, final int level, final int experience,
        final int experienceToNextLevel, final int skillPoints, final int[] factionReputation,
        final int[] questStates) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player != null && player.hasCapability(PlayerData.CAPABILITY, null)) {
                    PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
                    data.setAttributes(strength, agility, vitality, intellect, willpower);
                    data.setCorruption(corruption);
                    data.setThermalStress(thermalStress);
                    data.setResourcesFromSync(stamina, mana);
                    data.setProgressionFromSync(level, experience, skillPoints);
                    for (com.darkworld.core.DarkFaction faction : com.darkworld.core.DarkFaction.values()) {
                        if (faction.ordinal() < factionReputation.length)
                            data.setFactionReputationFromSync(faction, factionReputation[faction.ordinal()]);
                    }
                    for (int i = 0; i < QUEST_IDS.length; i++) {
                        if (i < questStates.length) data.setQuestState(QUEST_IDS[i], questStates[i]);
                    }
                }
            }
        });
    }
}
