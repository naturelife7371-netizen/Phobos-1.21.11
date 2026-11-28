package me.earth.earthhack.pingbypass.protocol;

import io.netty.buffer.Unpooled;
import me.earth.earthhack.impl.util.network.CustomPacket;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ServerCommonPacketListener;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;

import java.io.IOException;

@SuppressWarnings("NullableProblems")
public abstract class C2SPacket implements Packet<ServerCommonPacketListener>,
    CustomPacket, PbPacket<ServerPlayPacketListener> {
    private final int id;
    private PacketByteBuf buffer;

    public C2SPacket(int id) {
        this.id = id;
    }

    @Override
    public PacketType<? extends Packet<ServerCommonPacketListener>> getPacketType() {
        return PbCustomPayload.C2S_TYPE;
    }

    @Override
    public void apply(ServerCommonPacketListener listener) {
        listener.onCustomPayload(new CustomPayloadC2SPacket(toPayload()));
    }

    @Override
    public Packet<?> toPacket() {
        return new CustomPayloadC2SPacket(toPayload());
    }

    public PbCustomPayload toPayload() {
        return new PbCustomPayload(getBufferData());
    }

    @Override
    public int getId() {
        return id;
    }

    public PacketByteBuf getBufferData() {
        if (buffer == null) {
            buffer = new PacketByteBuf(Unpooled.buffer());
            writePacketData(buffer);
        }

        return buffer;
    }

    public void writePacketData(PacketByteBuf buf) {
        buf.writeVarInt(id);
        try {
            this.writeInnerBuffer(buf);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
