package me.earth.earthhack.impl.util.network;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.network.INetworkManager;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;

public class NetworkUtil implements Globals
{
    /**
     * Sends the given Packet safely (Packet won't be send
     * if the client has no active connection).
     *
     * @param packet the packet to send.
     */
    public static void send(Packet<?> packet)
    {
        ClientPlayNetworkHandler connection = mc.getNetworkHandler();
        if (connection != null)
        {
            connection.sendPacket(packet);
        }
    }

    /**
     * Convenience Method, calls
     * {@link INetworkManager#sendPacketNoEvent(Packet)}.
     *
     * @param packet the packet to send.
     * @return the packet or null if failed.
     */
    @SuppressWarnings("UnusedReturnValue")
    public static Packet<?> sendPacketNoEvent(Packet<?> packet)
    {
        return sendPacketNoEvent(packet, true);
    }

    /**
     * Convenience Method, calls
     * {@link INetworkManager#sendPacketNoEvent(Packet, boolean)}.
     *
     * @param packet the packet to send.
     * @param post if a post event should be send.
     * @return the packet or null if failed.
     */
    public static Packet<?> sendPacketNoEvent(Packet<?> packet, boolean post)
    {
        ClientPlayNetworkHandler connection = mc.getNetworkHandler();
        if (connection != null)
        {
            ClientConnection manager = connection.getConnection();
            if (manager != null)
            {
                return ((INetworkManager) manager)
                        .sendPacketNoEvent(packet, post);
            }
        }

        return null;
    }

    public static boolean receive(Packet<ClientPlayPacketListener> packet)
    {
        ClientPlayNetworkHandler handler = mc.getNetworkHandler();
        if (handler != null)
        {
            return receive(packet, handler.getConnection());
        }

        return false;
    }

    public static boolean receive(Packet<ClientPlayPacketListener> packet,
                                  ClientConnection manager)
    {
        PacketEvent.Receive<Packet<ClientPlayPacketListener>> e =
                new PacketEvent.Receive<>(packet, manager);
        Bus.EVENT_BUS.post(e, packet.getClass());
        if (e.isCancelled())
        {
            return false;
        }

        // The player (and its handler) can disappear while an asynchronous
        // fake-player packet is being delivered.
        if (mc.player == null || mc.player.networkHandler == null)
        {
            return false;
        }

        packet.apply(mc.player.networkHandler);

        for (Runnable runnable : e.getPostEvents())
        {
            runnable.run();
        }

        return true;
    }

}
