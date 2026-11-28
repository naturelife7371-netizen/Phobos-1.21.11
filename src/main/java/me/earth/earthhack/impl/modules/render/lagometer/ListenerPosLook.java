package me.earth.earthhack.impl.modules.render.lagometer;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;

final class ListenerPosLook extends
        ModuleListener<LagOMeter, PacketEvent.Receive<PlayerPositionLookS2CPacket>>
{
    public ListenerPosLook(LagOMeter module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MAX_VALUE,
                PlayerPositionLookS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlayerPositionLookS2CPacket> event)
    {
        module.teleported.set(false);
        Entity player = RotationUtil.getRotationPlayer();
        if (player == null)
        {
            return;
        }

        PlayerPositionLookS2CPacket packet = event.getPacket();
        double x = packet.change().position().x;
        double y = packet.change().position().y;
        double z = packet.change().position().z;
        float yaw = packet.change().yaw();
        float pitch = packet.change().pitch();

        if (packet.relatives().contains(PositionFlag.X))
        {
            x += player.getX();
        }

        if (packet.relatives().contains(PositionFlag.Y))
        {
            y += player.getY();
        }

        if (packet.relatives().contains(PositionFlag.Z))
        {
            z += player.getZ();
        }

        if (packet.relatives().contains(PositionFlag.X_ROT))
        {
            pitch += player.getPitch();
        }

        if (packet.relatives().contains(PositionFlag.Y_ROT))
        {
            yaw += player.getYaw();
        }

        module.x = x;
        module.y = y;
        module.z = z;
        module.yaw = yaw;
        module.pitch = pitch;
    }

}
