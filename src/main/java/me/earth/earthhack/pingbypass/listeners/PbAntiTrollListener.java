package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;

/**
 * Prevents servers from trolling us with PingBypass packets.
 */
public class PbAntiTrollListener
    extends EventListener<PacketEvent.Receive<CustomPayloadS2CPacket>> {
    public PbAntiTrollListener() {
        super(PacketEvent.Receive.class,
              Integer.MAX_VALUE,
              CustomPayloadS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<CustomPayloadS2CPacket> event) {
        if ("PingBypass".equalsIgnoreCase(PbCustomPayload.getChannelName(event.getPacket()))
                && (PingBypass.isServer() || !PingBypassModule.CACHE.isEnabled()))
        {
            Earthhack.getLogger().warn("Received unexpected PingBypass CustomPayload!");
            event.setCancelled(true);
            event.setPingBypassCancelled(true);
            // Cancelled here means no module listener will decode the payload.
            PacketByteBuf buffer = PbCustomPayload.getBuffer(event.getPacket());
            if (buffer.refCnt() > 0) {
                buffer.release();
            }
        }
    }

}
