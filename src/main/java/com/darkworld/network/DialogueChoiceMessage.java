package com.darkworld.network;

import com.darkworld.entity.EntitySettlementNPC;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;

/** Client choice request. The server resolves the NPC, range and current choice list again. */
public final class DialogueChoiceMessage implements IMessage {
    private int npcId;
    private int choice;
    public DialogueChoiceMessage() { }
    public DialogueChoiceMessage(int npcId, int choice) { this.npcId = npcId; this.choice = choice; }
    @Override public void fromBytes(ByteBuf buf) { npcId = buf.readInt(); choice = buf.readUnsignedByte(); }
    @Override public void toBytes(ByteBuf buf) { buf.writeInt(npcId); buf.writeByte(Math.max(0, Math.min(255, choice))); }

    public static final class Handler implements IMessageHandler<DialogueChoiceMessage, IMessage> {
        @Override public IMessage onMessage(final DialogueChoiceMessage message, final MessageContext context) {
            if (context.side == Side.SERVER) {
                final EntityPlayerMP player = context.getServerHandler().player;
                player.getServerWorld().addScheduledTask(new Runnable() {
                    @Override public void run() {
                        if (!player.isEntityAlive() || player.world == null) return;
                        net.minecraft.entity.Entity entity = player.world.getEntityByID(message.npcId);
                        if (!(entity instanceof EntitySettlementNPC)) return;
                        EntitySettlementNPC npc = (EntitySettlementNPC) entity;
                        if (!npc.isEntityAlive() || player.getDistanceSq(npc) > 36.0D) return;
                        npc.handleDialogueChoice(player, message.choice);
                    }
                });
            }
            return null;
        }
    }
}
