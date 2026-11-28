package me.earth.earthhack.impl.modules.combat.autothirtytwok;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.CPacketPlayerListener;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

final class ListenerCPacketPlayer extends CPacketPlayerListener {

    private final Auto32k module;

    public ListenerCPacketPlayer(Auto32k module)
    {
        this.module = module;
    }

    @Override
    protected void onPacket(PacketEvent.Send<PlayerMoveC2SPacket> event) {
        module.onCPacketPlayer(event.getPacket());
    }

    @Override
    protected void onPosition(PacketEvent.Send<PlayerMoveC2SPacket.PositionAndOnGround> event) {
        module.onCPacketPlayer(event.getPacket());
    }

    @Override
    protected void onRotation(PacketEvent.Send<PlayerMoveC2SPacket.LookAndOnGround> event) {
        module.onCPacketPlayer(event.getPacket());
    }

    @Override
    protected void onPositionRotation(PacketEvent.Send<PlayerMoveC2SPacket.Full> event) {
        module.onCPacketPlayer(event.getPacket());
    }

}
