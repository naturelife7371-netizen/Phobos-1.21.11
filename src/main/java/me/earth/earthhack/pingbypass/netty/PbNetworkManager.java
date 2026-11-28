package me.earth.earthhack.pingbypass.netty;

import me.earth.earthhack.impl.core.ducks.network.INetworkManager;
import me.earth.earthhack.impl.event.events.network.DisconnectEvent;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.pingbypass.event.PbDisconnectEvent;
import me.earth.earthhack.pingbypass.event.PbPacketEvent;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class PbNetworkManager extends ClientConnection implements INetworkManager {
    public PbNetworkManager(NetworkSide packetDirection) {
        super(packetDirection);
    }

    @Override
    public boolean isPingBypass() {
        return true;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public void disconnect(Text message) {
        super.disconnect(message);
    }

    @Override
    public <T extends Packet<?>> PacketEvent.Send<T> getSendEvent(T packet) {
        return new PbPacketEvent.S2C<>(packet);
    }

    @Override
    public <T extends Packet<?>> PacketEvent.Receive<T> getReceive(T packet) {
        return new PbPacketEvent.C2S<>(packet, this);
    }

    @Override
    public <T extends Packet<?>> PacketEvent.Post<T> getPost(T packet) {
        return new PbPacketEvent.C2SPost<>(packet);
    }

    @Override
    public <T extends Packet<?>> PacketEvent.NoEvent<T> getNoEvent(T packet, boolean post) {
        return new PbPacketEvent.S2CNoEvent<>(packet, post);
    }

    @Override
    public DisconnectEvent getDisconnect(Text component) {
        return new PbDisconnectEvent(component, this);
    }

}
