package me.earth.earthhack.impl.modules.movement.nofall;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.CPacketPlayerListener;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

final class ListenerPlayerPackets extends CPacketPlayerListener
        implements Globals
{
    public final NoFall module;

    public ListenerPlayerPackets(NoFall module)
    {
        this.module = module;
    }

    @Override
    protected void onPacket(PacketEvent.Send<PlayerMoveC2SPacket> event)
    {
        onPacket(event, event.getPacket());
    }

    @Override
    protected void onPosition(PacketEvent.Send<PlayerMoveC2SPacket.PositionAndOnGround> event)
    {
        onPacket(event, event.getPacket());
    }

    @Override
    protected void onRotation(PacketEvent.Send<PlayerMoveC2SPacket.LookAndOnGround> event)
    {
        onPacket(event, event.getPacket());
    }

    @Override
    protected void onPositionRotation(PacketEvent.Send<PlayerMoveC2SPacket.Full> event)
    {
        onPacket(event, event.getPacket());
    }

    private void onPacket(PacketEvent.Send<? extends PlayerMoveC2SPacket> event,
                          PlayerMoveC2SPacket packet)
    {
        switch(module.mode.getValue())
        {
            case Packet:
                if (mc.player.fallDistance > 3.0F)
                {
                    resend(event, copy(packet, null, true));
                }
                break;
            case Anti:
                if (mc.player.fallDistance > 3.0F)
                {
                    resend(event, copy(
                            packet,
                            mc.player.getY() + 0.10000000149011612,
                            packet.isOnGround()));
                }
                break;
            case AAC:
                if (mc.player.fallDistance > 3.0F)
                {
                    mc.player.setOnGround(true);
                    mc.player.getAbilities().flying = true;
                    mc.player.getAbilities().allowFlying = true;
                    resend(event, copy(packet, null, false));
                    mc.player.velocityDirty = true;
                    mc.player.getAbilities().flying = false;
                    mc.player.jump();
                }
                break;
        }
    }

    private static void resend(PacketEvent.Send<? extends PlayerMoveC2SPacket> event,
                               PlayerMoveC2SPacket packet)
    {
        NetworkUtil.sendPacketNoEvent(packet);
        event.setCancelled(true);
    }

    /**
     * PlayerMoveC2SPacket is immutable in 1.21.11, so create a copy with the
     * requested position/onGround values. A null y keeps the original value.
     */
    private static PlayerMoveC2SPacket copy(PlayerMoveC2SPacket p,
                                            Double y,
                                            boolean onGround)
    {
        double x = p.getX(0.0);
        double newY = y == null ? p.getY(0.0) : y;
        double z = p.getZ(0.0);
        float yaw = p.getYaw(0.0f);
        float pitch = p.getPitch(0.0f);
        boolean collision = p.horizontalCollision();

        if (p instanceof PlayerMoveC2SPacket.Full)
        {
            return new PlayerMoveC2SPacket.Full(
                    x, newY, z, yaw, pitch, onGround, collision);
        }
        if (p instanceof PlayerMoveC2SPacket.PositionAndOnGround)
        {
            return new PlayerMoveC2SPacket.PositionAndOnGround(
                    x, newY, z, onGround, collision);
        }
        if (p instanceof PlayerMoveC2SPacket.LookAndOnGround)
        {
            return new PlayerMoveC2SPacket.LookAndOnGround(
                    yaw, pitch, onGround, collision);
        }
        return new PlayerMoveC2SPacket.OnGroundOnly(onGround, collision);
    }

}
