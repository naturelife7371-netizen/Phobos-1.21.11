package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.CPacketPlayerListener;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.protocol.c2s.C2SActualPos;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class CPacketPlayerService extends SubscriberImpl implements Globals {
    public CPacketPlayerService() {
        this.listeners.addAll(new CPacketPlayerListener(Integer.MIN_VALUE) {
            @Override
            protected void onPacket(PacketEvent.Send<PlayerMoveC2SPacket> event) {
                CPacketPlayerService.this.onPacket();
            }

            @Override
            protected void onPosition(
                PacketEvent.Send<PlayerMoveC2SPacket.PositionAndOnGround> event) {
                CPacketPlayerService.this.onPacket();
            }

            @Override
            protected void onRotation(
                PacketEvent.Send<PlayerMoveC2SPacket.LookAndOnGround> event) {
                CPacketPlayerService.this.onPacket();
            }

            @Override
            protected void onPositionRotation(
                PacketEvent.Send<PlayerMoveC2SPacket.Full> event) {
                CPacketPlayerService.this.onPacket();
            }
        }.getListeners());
    }

    public void onPacket() {
        ClientPlayerEntity player = mc.player;
        if (PingBypassModule.CACHE.isEnabled()
            && !PingBypassModule.CACHE.get().isOld()
            && player != null) {
            player.networkHandler.sendPacket(new C2SActualPos(
                player.getX(), player.getY(), player.getZ()));
        }
    }

}
