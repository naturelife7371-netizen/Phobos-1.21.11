package me.earth.earthhack.impl.event.events.network;

import net.minecraft.network.ClientConnection;
import net.minecraft.text.Text;

public class IntegratedDisconnectEvent extends DisconnectEvent {
    public IntegratedDisconnectEvent(Text component, ClientConnection manager) {
        super(component, manager);
    }

}
