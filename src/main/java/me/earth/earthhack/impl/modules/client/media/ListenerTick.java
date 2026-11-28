package me.earth.earthhack.impl.modules.client.media;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.client.pingbypass.packets.PayloadIDs;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.util.Identifier;

final class ListenerTick extends ModuleListener<Media, TickEvent>
{
    private static final CustomPayload.Id<PingBypassPayload> ID =
        new CustomPayload.Id<>(Identifier.of("earthhack", "pingbypass"));

    static
    {
        PayloadTypeRegistry.playC2S().register(ID, PingBypassPayload.CODEC);
    }

    public ListenerTick(Media module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (Media.PING_BYPASS.isEnabled() && Media.PING_BYPASS.get().isOld())
        {
            if (!module.pingBypassEnabled)
            {
                module.cache.clear();
            }

            module.pingBypassEnabled = true;
            if (mc.player == null)
            {
                module.send = false;
            }
            else if (!module.send)
            {
                mc.player.networkHandler.sendPacket(
                    new CustomPayloadC2SPacket(
                        new PingBypassPayload(PayloadIDs.NAME)));

                // BufferUtil.releaseBuffer(buffer);
                module.send = true;
            }
        }
        else if (module.pingBypassEnabled)
        {
            module.pingBypassEnabled = false;
            module.cache.clear();
        }
    }

    private record PingBypassPayload(short id) implements CustomPayload
    {
        private static final PacketCodec<PacketByteBuf, PingBypassPayload> CODEC =
            CustomPayload.codecOf(
                (payload, buffer) -> buffer.writeShort(payload.id),
                buffer -> new PingBypassPayload(buffer.readShort()));

        @Override
        public Id<? extends CustomPayload> getId()
        {
            return ID;
        }
    }

}
