package me.earth.earthhack.impl.modules.client.media;

import io.netty.buffer.Unpooled;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.client.pingbypass.packets.PayloadIDs;
import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;

final class ListenerTick extends ModuleListener<Media, TickEvent>
{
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
                // The archive sent this short on the shared "PingBypass"
                // channel. Reuse that registered payload; registering a
                // second codec under the same id throws in Fabric.
                PacketByteBuf buffer = new PacketByteBuf(Unpooled.buffer());
                buffer.writeShort(PayloadIDs.NAME);
                mc.player.networkHandler.sendPacket(
                    new CustomPayloadC2SPacket(new PbCustomPayload(buffer)));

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
}
