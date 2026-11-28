package me.earth.earthhack.pingbypass.event;

import me.earth.earthhack.impl.event.events.network.DisconnectEvent;
import net.minecraft.network.ClientConnection;
import net.minecraft.text.Text;

public class PbDisconnectEvent extends DisconnectEvent {
    public PbDisconnectEvent(Text component, ClientConnection manager) {
        super(component, manager);
    }

}
