package me.earth.earthhack.impl.modules.movement.highjump;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;

final class ListenerExplosion extends
        ModuleListener<HighJump, PacketEvent.Receive<ExplosionS2CPacket>>
{
    public ListenerExplosion(HighJump module)
    {
        super(module, PacketEvent.Receive.class, ExplosionS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ExplosionS2CPacket> event)
    {
        if (module.explosions.getValue())
        {
            double y = event.getPacket().playerKnockback()
                    .map(v -> v.y).orElse(0.0);
            module.addVelocity(y);
        }
    }

}
