package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;

// TODO: this can allow us to make eating slightly faster etc.
final class ListenerSPacketEntityMetaData extends
        ModuleListener<Packets, PacketEvent.Receive<EntityTrackerUpdateS2CPacket>>
{
    public ListenerSPacketEntityMetaData(Packets module)
    {
        super(module, PacketEvent.Receive.class, EntityTrackerUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityTrackerUpdateS2CPacket> event)
    {

    }

}
