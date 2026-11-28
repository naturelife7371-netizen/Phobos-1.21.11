package me.earth.earthhack.impl.modules.movement.boatfly;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;

final class ListenerEntityLook extends
        ModuleListener<BoatFly, PacketEvent.Receive<EntityS2CPacket.Rotate>>
{

    public ListenerEntityLook(BoatFly module) {
        super(module, PacketEvent.Receive.class, EntityS2CPacket.Rotate.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityS2CPacket.Rotate> event) {
        ClientPlayerEntity player = mc.player;
        ClientWorld world = mc.world;
        if (player != null && world != null
                && player.getVehicle() != null && module.noForceBoatMove.getValue())
        {
            if (event.getPacket().getEntity(world) == player.getVehicle())
            {
                event.setCancelled(true);
            }
        }
    }

}
