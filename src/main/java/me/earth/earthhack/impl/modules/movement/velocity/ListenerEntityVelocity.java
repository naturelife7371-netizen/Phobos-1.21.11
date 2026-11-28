package me.earth.earthhack.impl.modules.movement.velocity;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;

final class ListenerEntityVelocity extends
        ModuleListener<Velocity, PacketEvent.Receive<EntityVelocityUpdateS2CPacket>>
{
    public ListenerEntityVelocity(Velocity module)
    {
        super(module, PacketEvent.Receive.class,
                -1000000,
                EntityVelocityUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityVelocityUpdateS2CPacket> event)
    {
        if (module.knockBack.getValue() && mc.player != null)
        {
            EntityVelocityUpdateS2CPacket velocity = event.getPacket();
            if (velocity.getEntityId() == mc.player.getId())
            {
                if (module.horizontal.getValue() == 0
                        && module.vertical.getValue() == 0)
                {
                    event.setCancelled(true);
                }
                else
                {
                    Vec3d v = velocity.getVelocity();
                    Vec3d scaled = new Vec3d(
                            v.x * module.horizontal.getValue(),
                            v.y * module.vertical.getValue(),
                            v.z * module.horizontal.getValue());
                    EntityVelocityUpdateS2CPacket toClient =
                            new EntityVelocityUpdateS2CPacket(
                                    velocity.getEntityId(), scaled);
                    if (PingBypass.isConnected()
                        && module.fixPingBypass.getValue())
                    {
                        event.setPingBypassCancelled(true);
                        PingBypass.sendPacket(toClient);
                    }
                    else
                    {
                        mc.player.networkHandler.sendPacket(toClient);
                    }
                    event.setCancelled(true);
                }
            }
        }
    }

}
