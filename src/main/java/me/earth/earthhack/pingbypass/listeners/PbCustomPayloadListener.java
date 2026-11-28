package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.pingbypass.event.PbPacketEvent;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;

public class PbCustomPayloadListener extends EventListener<PbPacketEvent.C2S<CustomPayloadC2SPacket>> {
    public PbCustomPayloadListener() {
        super(PbPacketEvent.C2S.class, CustomPayloadC2SPacket.class);
    }

    @Override
    public void invoke(PbPacketEvent.C2S<CustomPayloadC2SPacket> event) {
        if ("MC|Brand".equals(PbCustomPayload.getChannelName(event.getPacket()))) {
            event.setCancelled(true);
        } else if (!PbCustomPayload.getChannelName(event.getPacket()).equalsIgnoreCase("PingBypass")) {
            Earthhack.getLogger().info("CustomPayload: " + PbCustomPayload.getChannelName(event.getPacket()));
            if (!PbCustomPayload.getChannelName(event.getPacket()).startsWith("MC|")) {
                Earthhack.getLogger().warn("Cancelled CustomPayload: "
                                               + PbCustomPayload.getChannelName(event.getPacket()));
                event.setCancelled(true);
            }
        }
    }

}
