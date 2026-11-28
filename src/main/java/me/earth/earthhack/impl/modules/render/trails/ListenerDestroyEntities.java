package me.earth.earthhack.impl.modules.render.trails;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;

final class ListenerDestroyEntities extends ModuleListener<Trails, PacketEvent.Receive<EntitiesDestroyS2CPacket>> {

    public ListenerDestroyEntities(Trails module) {
        super(module, PacketEvent.Receive.class, EntitiesDestroyS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitiesDestroyS2CPacket> event) {
        for (int id : event.getPacket().getEntityIds()) {
            if (module.ids.containsKey(id)) {
                module.ids.get(id).play();
            }
        }
    }

}
