package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.core.ducks.entity.IEntity;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPosition;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;

final class ListenerEntityTeleport extends
        ModuleListener<Packets, PacketEvent.Receive<EntityPositionSyncS2CPacket>>
{
    public ListenerEntityTeleport(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE + 1,
                EntityPositionSyncS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityPositionSyncS2CPacket> event)
    {
        if (event.isCancelled() || !module.fastEntityTeleport.getValue())
        {
            return;
        }

        EntityPositionSyncS2CPacket packet = event.getPacket();
        Entity e = Managers.ENTITIES.getEntity(packet.id());
        if (e == null)
        {
            return;
        }

        event.setCancelled(module.cancelEntityTeleport.getValue());
        EntityPosition values = packet.values();
        Vec3d position = values.position();
        double x = position.x;
        double y = position.y;
        double z = position.z;

        long oldServerPosX = ((IEntity) e).getOldServerPosX();
        long oldServerPosY = ((IEntity) e).getOldServerPosY();
        long oldServerPosZ = ((IEntity) e).getOldServerPosZ();
        mc.execute(() -> {
            // EntityPositionSyncS2CPacket is a record in 1.21; the packet-side
            // setSetByPackets hook no longer exists, so only keep the entity.
            ((IEntity) e).setOldServerPos(
                oldServerPosX, oldServerPosY, oldServerPosZ);
        });

        e.updateTrackedPosition(x, y, z);

        if (!e.hasControllingPassenger())
        {
            float yaw   = values.yaw();
            float pitch = values.pitch();

            if (Math.abs(e.getX() - x) < 0.03125
                    && Math.abs(e.getY() - y) < 0.015625
                    && Math.abs(e.getZ() - z) < 0.03125)
            {
                if (module.miniTeleports.getValue()
                        && module.cancelEntityTeleport.getValue())
                {
                    e.updatePositionAndAngles(x, y, z, yaw, pitch);
                    if (module.volatileFix.getValue())
                    {
                        mc.execute(() -> e.updatePositionAndAngles(
                            x, y, z, yaw, pitch));
                    }

                    return;
                }

                e.updateTrackedPositionAndAngles(position, yaw, pitch);
            }
            else
            {
                e.updateTrackedPositionAndAngles(position, yaw, pitch);
            }

            e.setOnGround(packet.onGround());
        }
    }


}
