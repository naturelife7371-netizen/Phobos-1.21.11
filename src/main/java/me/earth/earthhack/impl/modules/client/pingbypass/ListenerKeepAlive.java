package me.earth.earthhack.impl.modules.client.pingbypass;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;

final class ListenerKeepAlive extends ModuleListener<PingBypassModule, PacketEvent.Receive<KeepAliveS2CPacket>>
{
    public ListenerKeepAlive(PingBypassModule module)
    {
        super(module, PacketEvent.Receive.class, KeepAliveS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<KeepAliveS2CPacket> event)
    {
        KeepAliveS2CPacket packet = event.getPacket();
        if (!module.handled
            && (!module.isOld() || (packet.getId() > 0 && packet.getId() < 1000)))
        {
            module.startTime = System.currentTimeMillis() - module.startTime;
            module.serverPing = (int) packet.getId();
            module.ping = module.startTime;
            module.handled = true;
            event.setCancelled(true);
        }
    }

}
