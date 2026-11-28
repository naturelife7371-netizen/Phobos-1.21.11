package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.impl.event.events.network.DisconnectEvent;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.nethandler.LoginHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.listener.ClientQueryPacketListener;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class PbDisconnectListener extends EventListener<DisconnectEvent> {
    private boolean allow;

    public PbDisconnectListener() {
        super(DisconnectEvent.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void invoke(DisconnectEvent event) {
        if (event.getManager().getPacketListener() instanceof ClientQueryPacketListener) {
            return;
        }

        ClientConnection manager = PingBypass.getNetworkManager();
        if (manager != null && !isAllowingDisconnect()) {
            MutableText component = Text.literal(
                "PingBypass disconnected from server:\n");
            component.append(event.getComponent());
            if (manager.getPacketListener() instanceof LoginHandler) {
                manager.send(
                    new net.minecraft.network.packet.s2c.common.DisconnectS2CPacket(
                        component));
                manager.disconnect(component);
            } else {
                manager.send(new DisconnectS2CPacket(component),
                                   o -> manager.disconnect(component));
            }
        }
    }

    public boolean isAllowingDisconnect() {
        return allow;
    }

    public void setAllow(boolean allow) {
        this.allow = allow;
    }
    
}
