package me.earth.earthhack.impl.event.events.network;

import net.minecraft.network.ClientConnection;
import net.minecraft.text.Text;

/**
 * Note that this event gets posted asynchronously!
 */
public class DisconnectEvent
{
    private final Text component;
    private final ClientConnection manager;

    public DisconnectEvent(Text component, ClientConnection manager)
    {
        this.component = component;
        this.manager = manager;
    }

    public Text getComponent()
    {
        return component;
    }

    public ClientConnection getManager()
    {
        return manager;
    }

}
