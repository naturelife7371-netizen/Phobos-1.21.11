package me.earth.earthhack.pingbypass.protocol;

import io.netty.buffer.Unpooled;
import me.earth.earthhack.impl.util.network.CustomPacket;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ClientCommonPacketListener;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;

import java.io.IOException;

@SuppressWarnings("NullableProblems")
public abstract class S2CPacket implements Packet<ClientCommonPacketListener>,
    CustomPacket, PbPacket<ClientPlayPacketListener> {
    private final int id;
    private volatile PacketByteBuf buffer;

    public S2CPacket(int id) {
        this.id = id;
    }

    @Override
    public PacketType<? extends Packet<ClientCommonPacketListener>> getPacketType() {
        return PbCustomPayload.S2C_TYPE;
    }

    @Override
    public void apply(ClientCommonPacketListener listener) {
        listener.onCustomPayload(new CustomPayloadS2CPacket(toPayload()));
    }

    @Override
    public Packet<?> toPacket() {
        return new CustomPayloadS2CPacket(toPayload());
    }

    public PbCustomPayload toPayload() {
        return new PbCustomPayload(getBufferData());
    }

    @Override
    public void execute(ClientConnection networkManager) {
        // NOP
    }

    @Override
    public int getId() {
        return id;
    }

    public PacketByteBuf getBufferData() {
        PacketByteBuf current = buffer;
        if (current == null) {
            synchronized (this) {
                current = buffer;
                if (current == null) {
                    current = new PacketByteBuf(Unpooled.buffer());
                    writePacketData(current);
                    buffer = current;
                }
            }
        }

        return current;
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
