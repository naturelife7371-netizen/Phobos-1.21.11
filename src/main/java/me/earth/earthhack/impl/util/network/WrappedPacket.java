package me.earth.earthhack.impl.util.network;

import net.minecraft.network.NetworkSide;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.state.NetworkState;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.registry.DynamicRegistryManager;

/**
 * Wraps a {@link Packet} into a {@link CustomPacket}.
 * Only works with packets that are {@link NetworkSide#SERVERBOUND}.
 */
public class WrappedPacket
        implements Packet<ServerPlayPacketListener>, CustomPacket
{
    private static final NetworkState SERVERBOUND_PLAY =
        PlayStateFactories.C2S.bind(
            RegistryByteBuf.makeFactory(DynamicRegistryManager.EMPTY),
            () -> false);

    private final Packet<ServerPlayPacketListener> wrapped;

    /**
     * Wraps the given packet in a CustomPacket.
     * It's really important that the given packet doesn't
     * form any loops with this packet. To be safe just
     * don't pass other CustomPackets in this constructor
     * unless you know what you are doing.
     *
     * @param wrapped the packet to wrap.
     */
    public WrappedPacket(Packet<ServerPlayPacketListener> wrapped)
    {
        this.wrapped = wrapped;
    }

    /**
     * Yarn 1.21.11 no longer exposes the numeric packet id from the state,
     * only a {@link PacketType} with an {@link net.minecraft.util.Identifier}.
     */
    @Override
    public int getId()
    {
        return wrapped.getPacketType().id().hashCode();
    }

    @Override
    public NetworkState getState()
    {
        return SERVERBOUND_PLAY;
    }

    @Override
    public PacketType<? extends Packet<ServerPlayPacketListener>> getPacketType()
    {
        return wrapped.getPacketType();
    }

    @Override
    public void apply(ServerPlayPacketListener handler)
    {
        wrapped.apply(handler);
    }

}
