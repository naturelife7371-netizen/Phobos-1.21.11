package me.earth.earthhack.impl.modules.movement.velocity;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

final class ListenerExplosion extends
        ModuleListener<Velocity, PacketEvent.Receive<ExplosionS2CPacket>>
{
    public ListenerExplosion(Velocity module)
    {
        super(module,
                PacketEvent.Receive.class,
                -1000000,
                ExplosionS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ExplosionS2CPacket> event)
    {
        if (module.explosions.getValue())
        {
            ExplosionS2CPacket packet = event.getPacket();
            Vec3d knockback = packet.playerKnockback().orElse(Vec3d.ZERO);
            Vec3d scaled = new Vec3d(
                    knockback.x * module.horizontal.getValue(),
                    knockback.y * module.vertical.getValue(),
                    knockback.z * module.horizontal.getValue());

            if (PingBypass.isConnected()
                && module.fixPingBypass.getValue())
            {
                event.setPingBypassCancelled(true);
                PingBypass.sendPacket(packet);
            }

            // ExplosionS2CPacket is an immutable record in 1.21.11, so the
            // original in-place mixin mutation is replaced by re-applying a
            // copy with scaled knockback.
            event.setCancelled(true);
            new ExplosionS2CPacket(
                    packet.center(),
                    packet.radius(),
                    packet.blockCount(),
                    packet.playerKnockback().isPresent()
                        ? java.util.Optional.of(scaled)
                        : java.util.Optional.empty(),
                    packet.explosionParticle(),
                    packet.explosionSound(),
                    packet.blockParticles()).apply(mc.player.networkHandler);
        }
    }

}
