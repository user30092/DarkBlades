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
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import com.darkworld.world.tall.TallChunkData;
import com.darkworld.world.tall.TallWorldRegistry;
import com.darkworld.world.settlement.SettlementMapData;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class NetworkHandler {
    private static final String[] QUEST_IDS = { "last_rations", "tempered_edge", "ashen_remnants", "void_pilgrimage", "oath_of_stone" };
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DarkBlades.MODID);
    private static boolean registered;
    private static final Map<UUID, Long> TALL_RESYNC_LAST_REQUEST = new HashMap<UUID, Long>();
    private static final long TALL_RESYNC_COOLDOWN_TICKS = 5L;
    private static final long TALL_RESYNC_ENTRY_TTL_TICKS = 1200L;

    private NetworkHandler() { }

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(PlayerDataSyncHandler.class, PlayerDataSyncMessage.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(WeatherSyncHandler.class, WeatherSyncMessage.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(DodgeRequestHandler.class, DodgeRequestMessage.class, 2, Side.SERVER);
        CHANNEL.registerMessage(AttributeUpgradeHandler.class, AttributeUpgradeMessage.class, 3, Side.SERVER);
        CHANNEL.registerMessage(DialogueOpenMessage.Handler.class, DialogueOpenMessage.class, 4, Side.CLIENT);
        CHANNEL.registerMessage(DialogueChoiceMessage.Handler.class, DialogueChoiceMessage.class, 5, Side.SERVER);
        CHANNEL.registerMessage(TallChunkSyncHandler.class, TallChunkSyncMessage.class, 6, Side.CLIENT);
        CHANNEL.registerMessage(TallBlockUpdateHandler.class, TallBlockUpdateMessage.class, 7, Side.CLIENT);
        CHANNEL.registerMessage(TallChunkResyncRequestHandler.class, TallChunkResyncRequestMessage.class, 8, Side.SERVER);
        CHANNEL.registerMessage(SettlementMapRequestHandler.class, SettlementMapRequestMessage.class, 9, Side.SERVER);
        CHANNEL.registerMessage(SettlementMapSyncHandler.class, SettlementMapSyncMessage.class, 10, Side.CLIENT);
        registered = true;
    }

    public static void sendTallChunk(EntityPlayerMP player, Chunk chunk, TallChunkData data) {
        if (player == null || chunk == null || data == null) return;
        NBTTagCompound payload = new NBTTagCompound();
        data.writeToNBT(payload);
        NBTTagList tileEntities = new NBTTagList();
        for (TileEntity tileEntity : chunk.getTileEntityMap().values()) {
            BlockPos pos = tileEntity.getPos();
            if (pos.getY() >= 0 && pos.getY() < 384) {
                tileEntities.appendTag(tileEntity.writeToNBT(new NBTTagCompound()));
            }
        }
        payload.setTag("TallTileEntities", tileEntities);
        CHANNEL.sendTo(new TallChunkSyncMessage(data.getDimensionId(), chunk.x, chunk.z, payload), player);
    }

    public static void sendTallBlockUpdate(World world, BlockPos pos,
                                           net.minecraft.block.state.IBlockState state,
                                           long revision) {
        if (world == null || world.isRemote || pos == null || state == null
            || !TallWorldRegistry.isTallDimension(world.provider.getDimension())) return;
        NBTTagCompound stateTag = NBTUtil.writeBlockState(new NBTTagCompound(), state);
        net.minecraft.tileentity.TileEntity tileEntity = world.getTileEntity(pos);
        NBTTagCompound tileEntityTag = tileEntity == null
            ? new NBTTagCompound() : tileEntity.writeToNBT(new NBTTagCompound());
        NetworkRegistry.TargetPoint target = new NetworkRegistry.TargetPoint(
            world.provider.getDimension(), pos.getX() + 0.5D, pos.getY() + 0.5D,
            pos.getZ() + 0.5D, 256.0D);
        CHANNEL.sendToAllAround(new TallBlockUpdateMessage(world.provider.getDimension(),
            pos.getX(), pos.getY(), pos.getZ(), revision, stateTag, tileEntityTag), target);
    }

    public static void requestTallChunkResync(int dimension, int chunkX, int chunkZ, long knownRevision) {
        if (!TallWorldRegistry.isTallDimension(dimension)) return;
        CHANNEL.sendToServer(new TallChunkResyncRequestMessage(
            dimension, chunkX, chunkZ, Math.max(0L, knownRevision)));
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

    public static void sendDialogue(EntityPlayerMP player, int npcId, String title, String body, List<String> choices) {
        if (player != null && choices != null) CHANNEL.sendTo(new DialogueOpenMessage(npcId, title, body, choices), player);
    }
    public static void sendDialogueChoice(int npcId, int choice) { CHANNEL.sendToServer(new DialogueChoiceMessage(npcId, choice)); }

    public static void sendDodgeRequest() { CHANNEL.sendToServer(new DodgeRequestMessage()); }

    public static void sendAttributeUpgrade(PlayerAttribute attribute) {
        if (attribute != null) CHANNEL.sendToServer(new AttributeUpgradeMessage(attribute.ordinal()));
    }

    public static void requestSettlementMap() {
        CHANNEL.sendToServer(new SettlementMapRequestMessage());
    }

    private static void sendSettlementMap(EntityPlayerMP player) {
        if (player == null || !player.isEntityAlive() || player.world == null) return;
        SettlementMapData data = SettlementMapData.get(player.world);
        if (data == null) return;
        NBTTagCompound snapshot = data.createClientSnapshot(player.world.provider.getDimension(),
            player.getPosition().getX(), player.getPosition().getZ());
        CHANNEL.sendTo(new SettlementMapSyncMessage(snapshot), player);
    }

    public static final class SettlementMapRequestMessage implements IMessage {
        @Override public void fromBytes(ByteBuf buf) { }
        @Override public void toBytes(ByteBuf buf) { }
    }

    public static final class SettlementMapRequestHandler
            implements IMessageHandler<SettlementMapRequestMessage, IMessage> {
        @Override public IMessage onMessage(SettlementMapRequestMessage message,
                                            final MessageContext context) {
            if (context.side == Side.SERVER) {
                final EntityPlayerMP player = context.getServerHandler().player;
                player.getServerWorld().addScheduledTask(new Runnable() {
                    @Override public void run() { sendSettlementMap(player); }
                });
            }
            return null;
        }
    }

    public static final class SettlementMapSyncMessage implements IMessage {
        private NBTTagCompound payload = new NBTTagCompound();
        public SettlementMapSyncMessage() { }
        public SettlementMapSyncMessage(NBTTagCompound payload) {
            this.payload = payload == null ? new NBTTagCompound() : payload;
        }
        @Override public void fromBytes(ByteBuf buf) {
            payload = ByteBufUtils.readTag(buf);
            if (payload == null) payload = new NBTTagCompound();
        }
        @Override public void toBytes(ByteBuf buf) { ByteBufUtils.writeTag(buf, payload); }
    }

    public static final class SettlementMapSyncHandler
            implements IMessageHandler<SettlementMapSyncMessage, IMessage> {
        @Override public IMessage onMessage(SettlementMapSyncMessage message, MessageContext context) {
            if (context.side == Side.CLIENT)
                DarkBlades.PROXY.handleSettlementMapSync(message.payload);
            return null;
        }
    }


    public static final class TallChunkSyncMessage implements IMessage {
        private int dimension, chunkX, chunkZ;
        private NBTTagCompound payload;
        public TallChunkSyncMessage() { }
        public TallChunkSyncMessage(int dimension, int chunkX, int chunkZ, NBTTagCompound payload) {
            this.dimension = dimension; this.chunkX = chunkX; this.chunkZ = chunkZ;
            this.payload = payload == null ? new NBTTagCompound() : payload;
        }
        @Override public void fromBytes(ByteBuf buf) {
            dimension = buf.readInt(); chunkX = buf.readInt(); chunkZ = buf.readInt();
            payload = ByteBufUtils.readTag(buf);
            if (payload == null) payload = new NBTTagCompound();
        }
        @Override public void toBytes(ByteBuf buf) {
            buf.writeInt(dimension); buf.writeInt(chunkX); buf.writeInt(chunkZ);
            ByteBufUtils.writeTag(buf, payload);
        }
    }

    public static final class TallChunkSyncHandler implements IMessageHandler<TallChunkSyncMessage, IMessage> {
        @Override public IMessage onMessage(final TallChunkSyncMessage message, MessageContext context) {
            if (context.side == Side.CLIENT) {
                DarkBlades.PROXY.handleTallChunkSync(message.dimension, message.chunkX,
                    message.chunkZ, message.payload);
            }
            return null;
        }
    }

    public static final class TallBlockUpdateMessage implements IMessage {
        private int dimension, x, y, z;
        private long revision;
        private NBTTagCompound state;
        private NBTTagCompound tileEntityData;
        public TallBlockUpdateMessage() { }
        public TallBlockUpdateMessage(int dimension, int x, int y, int z,
                                      long revision, NBTTagCompound state,
                                      NBTTagCompound tileEntityData) {
            this.dimension = dimension; this.x = x; this.y = y; this.z = z;
            this.revision = revision;
            this.state = state == null ? new NBTTagCompound() : state;
            this.tileEntityData = tileEntityData == null ? new NBTTagCompound() : tileEntityData;
        }
        @Override public void fromBytes(ByteBuf buf) {
            dimension = buf.readInt(); x = buf.readInt(); y = buf.readInt(); z = buf.readInt();
            revision = buf.readLong();
            state = ByteBufUtils.readTag(buf);
            if (state == null) state = new NBTTagCompound();
            tileEntityData = ByteBufUtils.readTag(buf);
            if (tileEntityData == null) tileEntityData = new NBTTagCompound();
        }
        @Override public void toBytes(ByteBuf buf) {
            buf.writeInt(dimension); buf.writeInt(x); buf.writeInt(y); buf.writeInt(z);
            buf.writeLong(revision);
            ByteBufUtils.writeTag(buf, state);
            ByteBufUtils.writeTag(buf, tileEntityData);
        }
    }

    public static final class TallBlockUpdateHandler implements IMessageHandler<TallBlockUpdateMessage, IMessage> {
        @Override public IMessage onMessage(final TallBlockUpdateMessage message, MessageContext context) {
            if (context.side == Side.CLIENT) {
                DarkBlades.PROXY.handleTallBlockUpdate(message.dimension, message.x,
                    message.y, message.z, message.revision, message.state, message.tileEntityData);
            }
            return null;
        }
    }

    public static final class TallChunkResyncRequestMessage implements IMessage {
        private int dimension, chunkX, chunkZ;
        private long knownRevision;
        public TallChunkResyncRequestMessage() { }
        public TallChunkResyncRequestMessage(int dimension, int chunkX, int chunkZ, long knownRevision) {
            this.dimension = dimension; this.chunkX = chunkX; this.chunkZ = chunkZ;
            this.knownRevision = knownRevision;
        }
        @Override public void fromBytes(ByteBuf buf) {
            dimension = buf.readInt(); chunkX = buf.readInt(); chunkZ = buf.readInt();
            knownRevision = buf.readLong();
        }
        @Override public void toBytes(ByteBuf buf) {
            buf.writeInt(dimension); buf.writeInt(chunkX); buf.writeInt(chunkZ);
            buf.writeLong(knownRevision);
        }
    }

    public static final class TallChunkResyncRequestHandler
            implements IMessageHandler<TallChunkResyncRequestMessage, IMessage> {
        @Override public IMessage onMessage(final TallChunkResyncRequestMessage message,
                                            final MessageContext context) {
            if (context.side == Side.SERVER) {
                final EntityPlayerMP player = context.getServerHandler().player;
                player.getServerWorld().addScheduledTask(new Runnable() {
                    @Override public void run() {
                        World world = player.getServerWorld();
                        if (world == null || !player.isEntityAlive()
                            || message.knownRevision < 0L
                            || world.provider.getDimension() != message.dimension
                            || !TallWorldRegistry.isTallDimension(message.dimension)
                            || message.chunkX < -1875000 || message.chunkX > 1875000
                            || message.chunkZ < -1875000 || message.chunkZ > 1875000) return;
                        int y = Math.max(0, Math.min(383, (int) player.posY));
                        BlockPos center = new BlockPos((message.chunkX << 4) + 8, y,
                            (message.chunkZ << 4) + 8);
                        if (!world.isBlockLoaded(center)
                            || player.getDistanceSq(center.getX() + 0.5D, player.posY,
                                center.getZ() + 0.5D) > 256.0D * 256.0D) return;

                        // A broken or hostile client must not turn a revision gap
                        // into an unbounded stream of full 24-section chunk snapshots.
                        long now = world.getTotalWorldTime();
                        UUID playerId = player.getUniqueID();
                        Long previousRequest = TALL_RESYNC_LAST_REQUEST.get(playerId);
                        if (previousRequest != null && now >= previousRequest.longValue()
                            && now - previousRequest.longValue() < TALL_RESYNC_COOLDOWN_TICKS) return;
                        TALL_RESYNC_LAST_REQUEST.put(playerId, now);
                        if (TALL_RESYNC_LAST_REQUEST.size() > 256) {
                            Iterator<Map.Entry<UUID, Long>> iterator =
                                TALL_RESYNC_LAST_REQUEST.entrySet().iterator();
                            while (iterator.hasNext()) {
                                Map.Entry<UUID, Long> entry = iterator.next();
                                if (now < entry.getValue().longValue()
                                    || now - entry.getValue().longValue() > TALL_RESYNC_ENTRY_TTL_TICKS) {
                                    iterator.remove();
                                }
                            }
                        }

                        Chunk chunk = world.getChunkProvider().getLoadedChunk(message.chunkX, message.chunkZ);
                        if (chunk == null) return;
                        TallChunkData data = chunk.getCapability(
                            com.darkworld.world.tall.TallChunkCapability.CAPABILITY, null);
                        if (data != null) sendTallChunk(player, chunk, data);
                    }
                });
            }
            return null;
        }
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
