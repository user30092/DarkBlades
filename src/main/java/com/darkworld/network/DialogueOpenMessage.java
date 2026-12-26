package com.darkworld.network;

import com.darkworld.DarkBlades;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.common.network.ByteBufUtils;

/** Server-to-client dialogue presentation packet. Choice IDs are positional and revalidated server-side. */
public final class DialogueOpenMessage implements IMessage {
    public int npcId;
    public String titleKey = "";
    public String bodyKey = "";
    public List<String> choices = new ArrayList<String>();
    public DialogueOpenMessage() { }
    public DialogueOpenMessage(int npcId, String title, String body, List<String> choices) {
        this.npcId = npcId; this.titleKey = title; this.bodyKey = body;
        this.choices = new ArrayList<String>(choices);
    }
    @Override public void fromBytes(ByteBuf buf) {
        npcId = buf.readInt();
        titleKey = ByteBufUtils.readUTF8String(buf);
        bodyKey = ByteBufUtils.readUTF8String(buf);
        int count = Math.max(0, Math.min(8, buf.readUnsignedByte()));
        choices.clear();
        for (int i = 0; i < count; i++) choices.add(ByteBufUtils.readUTF8String(buf));
    }
    @Override public void toBytes(ByteBuf buf) {
        buf.writeInt(npcId);
        ByteBufUtils.writeUTF8String(buf, titleKey);
        ByteBufUtils.writeUTF8String(buf, bodyKey);
        int count = Math.min(8, choices.size());
        buf.writeByte(count);
        for (int i = 0; i < count; i++) ByteBufUtils.writeUTF8String(buf, choices.get(i));
    }
    public static final class Handler implements IMessageHandler<DialogueOpenMessage, IMessage> {
        @Override public IMessage onMessage(final DialogueOpenMessage message, MessageContext context) {
            if (context.side == Side.CLIENT) DarkBlades.PROXY.handleDialogueOpen(
                    message.npcId, message.titleKey, message.bodyKey, message.choices);
            return null;
        }
    }
}
