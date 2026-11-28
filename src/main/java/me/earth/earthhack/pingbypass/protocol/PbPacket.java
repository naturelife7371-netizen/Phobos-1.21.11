package me.earth.earthhack.pingbypass.protocol;

import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;

import java.io.IOException;

public interface PbPacket<T extends PacketListener> {
    void readInnerBuffer(PacketByteBuf buf) throws IOException;

    void writeInnerBuffer(PacketByteBuf buf) throws IOException;

    void execute(ClientConnection networkManager) throws IOException;

    /**
     * @return the modern packet carrying this payload.
     */
    Packet<?> toPacket();
}
