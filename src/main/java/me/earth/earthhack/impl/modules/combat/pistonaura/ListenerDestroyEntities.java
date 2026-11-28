package me.earth.earthhack.impl.modules.combat.pistonaura;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;

final class ListenerDestroyEntities extends ModuleListener<PistonAura,
                                    PacketEvent.Receive<EntitiesDestroyS2CPacket>>
{
    public ListenerDestroyEntities(PistonAura module)
    {
        super(module, PacketEvent.Receive.class, EntitiesDestroyS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitiesDestroyS2CPacket> event)
    {
        if (module.destroyEntities.getValue())
        {
            for (int id : event.getPacket().getEntityIds())
            {
                if (id == module.entityId)
                {
                    mc.execute(() ->
                    {
                        if (module.current != null)
                        {
                            module.current.setValid(false);
                        }
                    });
                }
            }
        }
    }

}
