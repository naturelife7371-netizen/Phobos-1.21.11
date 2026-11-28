package me.earth.earthhack.impl.modules.render.crystalscale;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;

final class ListenerDestroyEntities extends ModuleListener<CrystalScale, PacketEvent.Receive<EntitiesDestroyS2CPacket>>
{
    public ListenerDestroyEntities(CrystalScale module)
    {
        super(module, PacketEvent.Receive.class, EntitiesDestroyS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitiesDestroyS2CPacket> event)
    {
        mc.execute(() ->
        {
            for (int id : event.getPacket().getEntityIds()) {
                module.scaleMap.remove(id);
            }
        });
    }

}
