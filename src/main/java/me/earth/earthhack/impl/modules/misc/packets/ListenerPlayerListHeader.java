package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;

import java.util.Objects;

final class ListenerPlayerListHeader extends
        ModuleListener<Packets,
                       PacketEvent.Receive<PlayerListHeaderS2CPacket>>
{
    public ListenerPlayerListHeader(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE + 1,
                PlayerListHeaderS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlayerListHeaderS2CPacket> event)
    {
        if (module.safeHeaders.getValue())
        {
            PlayerListHeaderS2CPacket packet = event.getPacket();
            if (packet.header().getString().isEmpty()
                    || packet.footer().getString().isEmpty())
            {
                event.setCancelled(true);
                mc.execute(() ->
                    packet.apply(
                        Objects.requireNonNull(mc.getNetworkHandler())));
            }
        }
    }

}
