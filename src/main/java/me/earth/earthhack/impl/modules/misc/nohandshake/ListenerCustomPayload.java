package me.earth.earthhack.impl.modules.misc.nohandshake;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.BrandCustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;

final class ListenerCustomPayload extends
        ModuleListener<NoHandShake, PacketEvent.Send<CustomPayloadC2SPacket>>
{
    public ListenerCustomPayload(NoHandShake module)
    {
        super(module, PacketEvent.Send.class, CustomPayloadC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<CustomPayloadC2SPacket> event)
    {
        CustomPayloadC2SPacket packet = event.getPacket();
        if (packet.payload() instanceof BrandCustomPayload)
        {
            event.setCancelled(true);
            mc.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(
                new BrandCustomPayload("vanilla")));
        }
    }

}
