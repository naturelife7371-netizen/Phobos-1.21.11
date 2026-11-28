package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;

public class PbPlayerDiggingListener extends EventListener<PacketEvent.Send<PlayerActionC2SPacket>> {
    public PbPlayerDiggingListener() {
        super(PacketEvent.Send.class, Integer.MAX_VALUE /* runs before PingBypass.PACKET_MANAGER! */, PlayerActionC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<PlayerActionC2SPacket> event) {
        if (event.getPacket().getAction() == PlayerActionC2SPacket.Action.RELEASE_USE_ITEM
            && PingBypass.PACKET_MANAGER.isUnAuthorized(event.getPacket())
            && PingBypass.isConnected()
            && PingBypass.PACKET_MANAGER.noThreadLocalFlag()) {
            event.setCancelled(true);
        }
    }

}
