package me.earth.earthhack.impl.modules.render.lagometer;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;

final class ListenerTeleport extends
        ModuleListener<LagOMeter, PacketEvent.Post<TeleportConfirmC2SPacket>>
{
    public ListenerTeleport(LagOMeter module)
    {
        super(module, PacketEvent.Post.class, TeleportConfirmC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Post<TeleportConfirmC2SPacket> event)
    {
        module.teleported.set(true);
    }

}
