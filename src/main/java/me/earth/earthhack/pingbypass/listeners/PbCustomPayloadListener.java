package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.pingbypass.event.PbPacketEvent;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;

public class PbCustomPayloadListener extends EventListener<PbPacketEvent.C2S<CustomPayloadC2SPacket>> {
    public PbCustomPayloadListener() {
        super(PbPacketEvent.C2S.class, CustomPayloadC2SPacket.class);
    }

    @Override
    public void invoke(PbPacketEvent.C2S<CustomPayloadC2SPacket> event) {
        String channel = PbCustomPayload.getChannelName(event.getPacket());
        if ("MC|Brand".equals(channel)) {
            event.setCancelled(true);
            release(event);
        } else if (!channel.equalsIgnoreCase("PingBypass")) {
            Earthhack.getLogger().info("CustomPayload: " + channel);
            if (!channel.startsWith("MC|")) {
                Earthhack.getLogger().warn("Cancelled CustomPayload: " + channel);
                event.setCancelled(true);
                release(event);
            }
        }
    }

    /** Cancelled packets never reach a handler, so release their copy here. */
    private static void release(PbPacketEvent.C2S<CustomPayloadC2SPacket> event) {
        PacketByteBuf buffer = PbCustomPayload.getBuffer(event.getPacket());
        if (buffer != null && buffer.refCnt() > 0) {
            buffer.release();
        }
    }

}
