package me.earth.earthhack.impl.modules.movement.speed;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

//TODO: Make this even better
final class ListenerExplosion extends
        ModuleListener<Speed, PacketEvent.Receive<ExplosionS2CPacket>>
{
    public ListenerExplosion(Speed module)
    {
        super(module, PacketEvent.Receive.class, ExplosionS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ExplosionS2CPacket> event)
    {
        if (module.explosions.getValue()
                && MovementUtil.isMoving()
                && Managers.NCP.passed(module.lagTime.getValue()))
        {
            ExplosionS2CPacket packet = event.getPacket();
            Vec3d knockback = packet.playerKnockback().orElse(Vec3d.ZERO);
            BlockPos pos = BlockPos.ofFloored(packet.center().x,
                                        packet.center().y,
                                        packet.center().z);

            if (mc.player.squaredDistanceTo(Vec3d.ofCenter(pos)) < 100
                    && (!module.directional.getValue()
                        || !MovementUtil.isInMovementDirection(packet.center().x,
                                                               packet.center().y,
                                                               packet.center().z)))
            {
                double speed = Math.sqrt(
                        knockback.x * knockback.x
                        + knockback.z * knockback.z);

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

                        if (mc.player.getVelocity().y > 0)
                        {
                            mc.player.setVelocity(mc.player.getVelocity().x, mc.player.getVelocity().y * module.vertical.getValue(), mc.player.getVelocity().z);
                        }
                    });
                }
            }
        }
    }

}
