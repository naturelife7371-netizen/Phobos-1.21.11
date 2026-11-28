package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CConfirmTransaction;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

public class PbTransactionListener extends EventListener<PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket>>
    implements Globals {
    public PbTransactionListener() {
        super(PacketEvent.Receive.class, ScreenHandlerSlotUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket> event) {
        event.setPingBypassCancelled(true);
        PingBypass.sendPacket(new S2CConfirmTransaction(event.getPacket()));
    }

}
