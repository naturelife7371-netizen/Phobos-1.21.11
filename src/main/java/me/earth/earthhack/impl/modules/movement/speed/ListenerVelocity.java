package me.earth.earthhack.impl.modules.movement.speed;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

final class ListenerVelocity extends
        ModuleListener<Speed, PacketEvent.Receive<EntityVelocityUpdateS2CPacket>>
{
    public ListenerVelocity(Speed module)
    {
        super(module, PacketEvent.Receive.class, EntityVelocityUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityVelocityUpdateS2CPacket> event)
    {
        EntityVelocityUpdateS2CPacket packet = event.getPacket();
        ClientPlayerEntity player = mc.player;
        if (player != null
                && packet.getEntityId() == player.getId()
                && !module.directional.getValue()
                && module.velocity.getValue())
        {
            double speed = Math.sqrt(
                    packet.getVelocity().x * packet.getVelocity().x
                            + packet.getVelocity().z * packet.getVelocity().z);

            module.lastExp = module.expTimer
                    .passed(module.coolDown.getValue())
                    ? speed
                    : (speed - module.lastExp);

            if (module.lastExp > 0)
            {
                module.expTimer.reset();
                mc.execute(() ->
                {
                    module.speed +=
                            module.lastExp * module.multiplier.getValue();

                    module.distance +=
                            module.lastExp * module.multiplier.getValue();

                    if (mc.player.getVelocity().y > 0
                            && module.vertical.getValue() != 0)
                    {
                        mc.player.setVelocity(mc.player.getVelocity().x, mc.player.getVelocity().y * module.vertical.getValue(), mc.player.getVelocity().z);
                    }
                });
            }
        }
    }

}
