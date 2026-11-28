package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;

import java.util.List;

final class ListenerDestroyEntities extends
        ModuleListener<Packets, PacketEvent.Receive<EntitiesDestroyS2CPacket>>
{
    public ListenerDestroyEntities(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                EntitiesDestroyS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitiesDestroyS2CPacket> event)
    {
        if (module.fastDestroyEntities.getValue())
        {
            List<Entity> entities = Managers.ENTITIES.getEntities();
            if (entities == null)
            {
                return;
            }

            for (int id : event.getPacket().getEntityIds())
            {
                for (Entity entity : entities)
                {
                    if (entity != null && entity.getId() == id)
                    {
                        entity.discard();
                    }
                }
            }
        }
    }

}

