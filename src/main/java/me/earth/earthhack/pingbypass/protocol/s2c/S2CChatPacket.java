package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import me.earth.earthhack.pingbypass.util.PbPacketUtil;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.message.MessageType;
import net.minecraft.text.TextCodecs;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;

import java.io.IOException;

public class S2CChatPacket extends S2CPacket implements Globals {
    private Text chatComponent;
    private MessageType type;
    private int id;

    public S2CChatPacket() {
        super(ProtocolIds.S2C_CHAT);
    }

    public S2CChatPacket(Text component) {
        this(component, new MessageType(MessageType.CHAT_TEXT_DECORATION,
                                        MessageType.CHAT_TEXT_DECORATION));
    }

    public S2CChatPacket(Text component, MessageType type) {
        this(component, type, 0);
    }

    public S2CChatPacket(Text component, MessageType type, int id) {
        super(ProtocolIds.S2C_CHAT);
        this.chatComponent = component;
        this.type = type;
        this.id = id;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        this.chatComponent = TextCodecs.PACKET_CODEC.decode(buf);
        this.type = MessageType.PACKET_CODEC.decode(
            new RegistryByteBuf(buf, PbPacketUtil.registryManager()));
        this.id = buf.readVarInt();
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) {
        TextCodecs.PACKET_CODEC.encode(buf, this.chatComponent);
        MessageType.PACKET_CODEC.encode(
            new RegistryByteBuf(buf, PbPacketUtil.registryManager()), this.type);
        buf.writeVarInt(this.id);
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(() -> {
            if (chatComponent != null) {
                ChatUtil.sendComponent(chatComponent, id);
            }
        });
    }

}
