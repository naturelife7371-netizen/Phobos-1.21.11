package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.core.ducks.entity.IEntity;
import me.earth.earthhack.impl.core.ducks.network.server.ISPacketEntity;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.SPacketEntityListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;

final class ListenerEntity extends SPacketEntityListener
{
    private final Packets packets;

    public ListenerEntity(Packets packets)
    {
        super(Integer.MIN_VALUE + 1);
        this.packets = packets;
    }

    @Override
    protected void onPacket
            (PacketEvent.Receive<EntityS2CPacket> event)
    {
        onEvent(event);
    }

    @Override
    protected void onPosition
            (PacketEvent.Receive<EntityS2CPacket.MoveRelative> event)
    {
        onEvent(event);
    }

    @Override
    protected void onRotation
            (PacketEvent.Receive<EntityS2CPacket.Rotate> event)
    {
        onEvent(event);
    }

    @Override
    protected void onPositionRotation
            (PacketEvent.Receive<EntityS2CPacket.RotateAndMoveRelative> event)
    {
        onEvent(event);
    }

    private void onEvent(PacketEvent.Receive<? extends EntityS2CPacket> event)
    {
        if (event.isCancelled() || !packets.fastEntities.getValue())
        {
            return;
        }

        EntityS2CPacket packet = event.getPacket();
        Entity e = packet.getEntity(mc.world);
        if (e == null)
        {
            return;
        }

        event.setCancelled(true);
        long oldServerPosX = ((IEntity) e).getOldServerPosX();
        long oldServerPosY = ((IEntity) e).getOldServerPosY();
        long oldServerPosZ = ((IEntity) e).getOldServerPosZ();
        mc.execute(() -> ((IEntity) e).setOldServerPos(
            oldServerPosX, oldServerPosY, oldServerPosZ));

        long serverPosX = oldServerPosX + packet.getDeltaX();
        long serverPosY = oldServerPosY + packet.getDeltaY();
        long serverPosZ = oldServerPosZ + packet.getDeltaZ();
        double x = serverPosX / 4096.0;
        double y = serverPosY / 4096.0;
        double z = serverPosZ / 4096.0;

        if (!e.hasControllingPassenger())
        {
            float yaw   = packet.hasRotation()
                            ? (float)(packet.getYaw() * 360) / 256.0f
                            : e.getYaw();
            float pitch = packet.hasRotation()
                            ? (float)(packet.getPitch() * 360) / 256.0f
                            : e.getPitch();

            e.setPosition(x, y, z);
            e.updateTrackedPosition(x, y, z);
            e.setYaw(yaw);
            e.setPitch(pitch);
            e.setOnGround(packet.isOnGround());
        }
    }

}
