package com.darkworld.network;

import com.darkworld.DarkBlades;
import com.darkworld.core.PlayerData;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

public final class NetworkHandler {
    private static final SimpleNetworkWrapper CHANNEL =
        NetworkRegistry.INSTANCE.newSimpleChannel(DarkBlades.MODID);
    private static boolean registered;

    private NetworkHandler() {
    }

    public static void register() {
        if (registered) return;
        CHANNEL.registerMessage(PlayerDataSyncHandler.class, PlayerDataSyncMessage.class, 0, Side.CLIENT);
        registered = true;
    }

    public static void sendPlayerData(EntityPlayerMP player, PlayerData data) {
        CHANNEL.sendTo(new PlayerDataSyncMessage(data), player);
    }

    public static final class PlayerDataSyncMessage implements IMessage {
        private double strength, agility, vitality, intellect, willpower;
        private float corruption;

        public PlayerDataSyncMessage() {
        }

        public PlayerDataSyncMessage(PlayerData data) {
            strength = data.getStrength();
            agility = data.getAgility();
            vitality = data.getVitality();
            intellect = data.getIntellect();
            willpower = data.getWillpower();
            corruption = data.getCorruption();
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            strength = buf.readDouble();
            agility = buf.readDouble();
            vitality = buf.readDouble();
            intellect = buf.readDouble();
            willpower = buf.readDouble();
            corruption = buf.readFloat();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeDouble(strength);
            buf.writeDouble(agility);
            buf.writeDouble(vitality);
            buf.writeDouble(intellect);
            buf.writeDouble(willpower);
            buf.writeFloat(corruption);
        }
    }

    public static final class PlayerDataSyncHandler
            implements IMessageHandler<PlayerDataSyncMessage, IMessage> {
        @Override
        public IMessage onMessage(final PlayerDataSyncMessage message, MessageContext context) {
            if (context.side == Side.CLIENT) {
                DarkBlades.PROXY.handlePlayerDataSync(
                    message.strength, message.agility, message.vitality,
                    message.intellect, message.willpower, message.corruption
                );
            }
            return null;
        }
    }
}
