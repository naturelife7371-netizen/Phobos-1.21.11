package me.earth.earthhack.impl.modules.movement.highjump;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

final class ListenerVelocity extends
        ModuleListener<HighJump, PacketEvent.Receive<EntityVelocityUpdateS2CPacket>>
{
    public ListenerVelocity(HighJump module)
    {
        super(module, PacketEvent.Receive.class, EntityVelocityUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityVelocityUpdateS2CPacket> event)
    {
        ClientPlayerEntity player = mc.player;
        EntityVelocityUpdateS2CPacket packet = event.getPacket();
        if (module.velocity.getValue()
                && player != null
                && player.getId() == packet.getEntityId())
        {
            double y = packet.getVelocity().y;
            module.addVelocity(y);
        }
    }

}
