package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CGameProfile;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

public class PbLoginSuccessService
    extends EventListener<PacketEvent.Receive<LoginSuccessS2CPacket>> {
    public PbLoginSuccessService() {
        super(PacketEvent.Receive.class,
              Integer.MIN_VALUE,
              LoginSuccessS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<LoginSuccessS2CPacket> event) {
        if (!event.isPingBypassCancelled()) {
            PingBypass.sendPacket(
                new S2CGameProfile(event.getPacket().profile()));
        }
    }

}
