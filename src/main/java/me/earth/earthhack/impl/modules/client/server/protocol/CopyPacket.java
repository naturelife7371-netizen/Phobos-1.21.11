package me.earth.earthhack.impl.modules.client.server.protocol;

import me.earth.earthhack.impl.util.network.CustomPacket;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.Identifier;

public class CopyPacket
        implements Packet<ServerPlayPacketListener>, CustomPacket
{
    private static final PacketType<CopyPacket> TYPE =
        new PacketType<>(NetworkSide.CLIENTBOUND,
                         Identifier.of("earthhack", "copy"));

    private final byte[] buffer;
    private final int ordinal;
    private final int offset;
    private final int id;

    public CopyPacket(int id, int ordinal, byte[] buffer)
    {
        this(id, ordinal, buffer, 0);
    }

    public CopyPacket(int id, int ordinal, byte[] buffer, int offset)
    {
        this.id      = id;
        this.ordinal = ordinal;
        this.buffer  = buffer;
        this.offset  = offset;
    }

    @Override
    public int getId() throws Exception
    {
        return id;
    }

    @Override
    public PacketType<CopyPacket> getPacketType()
    {
        return TYPE;
    }

    @Override
    public void apply(ServerPlayPacketListener handler)
    {
        throw new UnsupportedOperationException();
    }

}
