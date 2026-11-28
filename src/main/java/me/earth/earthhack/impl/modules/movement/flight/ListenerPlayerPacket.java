package me.earth.earthhack.impl.modules.movement.flight;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.CPacketPlayerListener;
import me.earth.earthhack.impl.modules.movement.flight.mode.FlightMode;
import me.earth.earthhack.impl.util.network.NetworkUtil;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

final class ListenerPlayerPacket extends CPacketPlayerListener implements Globals
{
    private final Flight module;

    public ListenerPlayerPacket(Flight module)
    {
        this.module = module;
    }

    @Override
    protected void onPacket(PacketEvent.Send<PlayerMoveC2SPacket> event)
    {
        onCPacket(event);
    }

    @Override
    protected void onPosition(PacketEvent.Send<PlayerMoveC2SPacket.PositionAndOnGround> event)
    {
        onCPacket(event);
    }

    @Override
    protected void onRotation(PacketEvent.Send<PlayerMoveC2SPacket.LookAndOnGround> event)
    {
        onCPacket(event);
    }

    @Override
    protected void onPositionRotation(PacketEvent.Send<PlayerMoveC2SPacket.Full> event)
    {
        onCPacket(event);
    }

    private void onCPacket(PacketEvent.Send<? extends PlayerMoveC2SPacket> packet)
    {
        if (module.mode.getValue() == FlightMode.AAC)
        {
            if (mc.player.fallDistance > 3.8f)
            {
                // PlayerMoveC2SPacket fields are final in 1.21.11, so the
                // original in-place mixin mutation is replaced by a copy.
                NetworkUtil.sendPacketNoEvent(
                        withOnGround(packet.getPacket(), true));
                packet.setCancelled(true);
                mc.player.fallDistance = 0.0f;
            }
        }
        else if (module.mode.getValue() == FlightMode.ConstantiamNew
                && module.constNewStage == 0)
        {
            packet.setCancelled(true);
        }

        if (module.mode.getValue() == FlightMode.Constantiam
                && module.clipped)
        {
            // mc.player.setPos(mc.player.getX(), mc.player.getY() + 0.032, mc.player.getZ());
            // module.clipped = false;
        }
    }

    private static PlayerMoveC2SPacket withOnGround(PlayerMoveC2SPacket p,
                                                    boolean onGround)
    {
        if (p instanceof PlayerMoveC2SPacket.Full)
        {
            return new PlayerMoveC2SPacket.Full(
                    p.getX(0.0), p.getY(0.0), p.getZ(0.0),
                    p.getYaw(0.0f), p.getPitch(0.0f),
                    onGround, p.horizontalCollision());
        }
        if (p instanceof PlayerMoveC2SPacket.PositionAndOnGround)
        {
            return new PlayerMoveC2SPacket.PositionAndOnGround(
                    p.getX(0.0), p.getY(0.0), p.getZ(0.0),
                    onGround, p.horizontalCollision());
        }
        if (p instanceof PlayerMoveC2SPacket.LookAndOnGround)
        {
            return new PlayerMoveC2SPacket.LookAndOnGround(
                    p.getYaw(0.0f), p.getPitch(0.0f),
                    onGround, p.horizontalCollision());
        }
        return new PlayerMoveC2SPacket.OnGroundOnly(
                onGround, p.horizontalCollision());
    }

}
