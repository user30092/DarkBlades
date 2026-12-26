package com.darkworld.network;

import com.darkworld.DarkBlades;
import com.darkworld.combat.DarkDodgeService;
import com.darkworld.core.DarkFaction;
import com.darkworld.core.PlayerData;
import com.darkworld.core.PlayerAttribute;
import com.darkworld.environment.DarkWeatherService;
import com.darkworld.environment.DarkWeatherType;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;\nimport java.util.List;

public final class NetworkHandler {
    private static final String[] QUEST_IDS = { "last_rations", "tempered_edge", "ashen_remnants", "void_pilgrimage", "oath_of_stone" };
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DarkBlades.MODID);
    private static boolean registered;

    private NetworkHandler() { }

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(PlayerDataSyncHandler.class, PlayerDataSyncMessage.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(WeatherSyncHandler.class, WeatherSyncMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(DodgeRequestHandler.class, DodgeRequestMessage.class, 2, Side.SERVER);
        CHANNEL.registerMessage(AttributeUpgradeHandler.class, AttributeUpgradeMessage.class, 3, Side.SERVER);\n        CHANNEL.registerMessage(DialogueOpenMessage.Handler.class, DialogueOpenMessage.class, 4, Side.CLIENT);\n        CHANNEL.registerMessage(DialogueChoiceMessage.Handler.class, DialogueChoiceMessage.class, 5, Side.SERVER);
        registered = true;
    }

    public static void sendPlayerData(EntityPlayerMP player, PlayerData data) {
        CHANNEL.sendTo(new PlayerDataSyncMessage(data), player);
    }

    public static void sendWeather(EntityPlayerMP player) {
        if (player == null || player.world == null) return;
        Biome biome = player.world.getBiome(player.getPosition());
        DarkWeatherType weather = DarkWeatherService.getWeather(player.world, biome);
        CHANNEL.sendTo(new WeatherSyncMessage(weather.ordinal()), player);
    }

    public static void sendDialogue(EntityPlayerMP player, int npcId, String title, String body, List<String> choices) {\n        if (player != null && choices != null) CHANNEL.sendTo(new DialogueOpenMessage(npcId, title, body, choices), player);\n    }\n    public static void sendDialogueChoice(int npcId, int choice) { CHANNEL.sendToServer(new DialogueChoiceMessage(npcId, choice)); }\n\n    public static void sendDodgeRequest() { CHANNEL.sendToServer(new DodgeRequestMessage()); }

    public static void sendAttributeUpgrade(PlayerAttribute attribute) {
        if (attribute != null) CHANNEL.sendToServer(new AttributeUpgradeMessage(attribute.ordinal()));
    }

    public static final class AttributeUpgradeMessage implements IMessage {
        private int attributeOrdinal;
        public AttributeUpgradeMessage() { }
        public AttributeUpgradeMessage(int ordinal) { attributeOrdinal = ordinal; }
        @Override public void fromBytes(ByteBuf buf) { attributeOrdinal = buf.readUnsignedByte(); }
        @Override public void toBytes(ByteBuf buf) { buf.writeByte(Math.max(0, Math.min(255, attributeOrdinal))); }
    }

    public static final class AttributeUpgradeHandler implements IMessageHandler<AttributeUpgradeMessage, IMessage> {
        @Override public IMessage onMessage(final AttributeUpgradeMessage message, final MessageContext context) {
            if (context.side == Side.SERVER) {
                final EntityPlayerMP player = context.getServerHandler().player;
                player.getServerWorld().addScheduledTask(new Runnable() {
                    @Override public void run() {
                        PlayerAttribute[] values = PlayerAttribute.values();
                        if (message.attributeOrdinal < 0 || message.attributeOrdinal >= values.length
                                || !player.isEntityAlive() || !player.hasCapability(PlayerData.CAPABILITY, null)) return;
                        PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
                        if (data.upgradeAttribute(values[message.attributeOrdinal])) sendPlayerData(player, data);
                    }
                });
            }
            return null;
        }
    }

    public static final class DodgeRequestMessage implements IMessage {
        @Override public void fromBytes(ByteBuf buf) { }
        @Override public void toBytes(ByteBuf buf) { }
    }

    public static final class DodgeRequestHandler implements IMessageHandler<DodgeRequestMessage, IMessage> {
        @Override public IMessage onMessage(DodgeRequestMessage message, final MessageContext context) {
            if (context.side == Side.SERVER) {
                final EntityPlayerMP player = context.getServerHandler().player;
                player.getServerWorld().addScheduledTask(new Runnable() {
                    @Override public void run() { DarkDodgeService.tryDodge(player); }
                });
            }
            return null;
        }
    }

    public static final class WeatherSyncMessage implements IMessage {
        private int weather;
        public WeatherSyncMessage() { }
        public WeatherSyncMessage(int weather) { this.weather = weather; }
        @Override public void fromBytes(ByteBuf buf) { weather = buf.readUnsignedByte(); }
        @Override public void toBytes(ByteBuf buf) { buf.writeByte(Math.max(0, Math.min(255, weather))); }
    }

    public static final class WeatherSyncHandler implements IMessageHandler<WeatherSyncMessage, IMessage> {
        @Override public IMessage onMessage(final WeatherSyncMessage message, MessageContext context) {
            if (context.side == Side.CLIENT) DarkBlades.PROXY.handleWeatherSync(message.weather);
            return null;
        }
    }

    public static final class PlayerDataSyncMessage implements IMessage {
        private double strength, agility, vitality, intellect, willpower;
        private float corruption, thermalStress, stamina, mana;
        private int level, experience, experienceToNextLevel, skillPoints;
        private int[] reputation = new int[DarkFaction.values().length];
        private int[] questStates = new int[QUEST_IDS.length];

        public PlayerDataSyncMessage() { }

        public PlayerDataSyncMessage(PlayerData data) {
            strength = data.getStrength(); agility = data.getAgility(); vitality = data.getVitality();
            intellect = data.getIntellect(); willpower = data.getWillpower();
            corruption = data.getCorruption(); thermalStress = data.getThermalStress();
            stamina = data.getStamina(); mana = data.getMana(); level = data.getLevel();
            experience = data.getExperience(); experienceToNextLevel = data.getExperienceToNextLevel();
            skillPoints = data.getSkillPoints();
            for (DarkFaction faction : DarkFaction.values())
                reputation[faction.ordinal()] = data.getFactionReputation(faction);
            for (int i = 0; i < QUEST_IDS.length; i++)
                questStates[i] = data.getQuestState(QUEST_IDS[i]);
        }

        @Override public void fromBytes(ByteBuf buf) {
            strength = buf.readDouble(); agility = buf.readDouble(); vitality = buf.readDouble();
            intellect = buf.readDouble(); willpower = buf.readDouble();
            corruption = buf.readFloat(); thermalStress = buf.readFloat(); stamina = buf.readFloat(); mana = buf.readFloat();
            level = buf.readInt(); experience = buf.readInt(); experienceToNextLevel = buf.readInt(); skillPoints = buf.readInt();
            for (int i = 0; i < reputation.length; i++) reputation[i] = buf.readInt();
            for (int i = 0; i < questStates.length; i++) questStates[i] = buf.readUnsignedByte();
        }

        @Override public void toBytes(ByteBuf buf) {
            buf.writeDouble(strength); buf.writeDouble(agility); buf.writeDouble(vitality);
            buf.writeDouble(intellect); buf.writeDouble(willpower);
            buf.writeFloat(corruption); buf.writeFloat(thermalStress); buf.writeFloat(stamina); buf.writeFloat(mana);
            buf.writeInt(level); buf.writeInt(experience); buf.writeInt(experienceToNextLevel); buf.writeInt(skillPoints);
            for (int value : reputation) buf.writeInt(value);
            for (int state : questStates) buf.writeByte(Math.max(0, Math.min(3, state)));
        }
    }

    public static final class PlayerDataSyncHandler implements IMessageHandler<PlayerDataSyncMessage, IMessage> {
        @Override public IMessage onMessage(final PlayerDataSyncMessage message, MessageContext context) {
            if (context.side == Side.CLIENT) DarkBlades.PROXY.handlePlayerDataSync(
                message.strength, message.agility, message.vitality, message.intellect, message.willpower,
                message.corruption, message.thermalStress, message.stamina, message.mana, message.level,
                message.experience, message.experienceToNextLevel, message.skillPoints,
                message.reputation, message.questStates);
            return null;
        }
    }
}
