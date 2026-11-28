package me.earth.earthhack.impl.modules.combat.autothirtytwok;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;

final class ListenerCPacketCloseWindow extends ModuleListener<Auto32k, PacketEvent.Send<CloseHandledScreenC2SPacket>> {

    public ListenerCPacketCloseWindow(Auto32k module) {
        super(module, PacketEvent.Send.class, CloseHandledScreenC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<CloseHandledScreenC2SPacket> event) {
        module.onCPacketCloseWindow(event);
    }

}
