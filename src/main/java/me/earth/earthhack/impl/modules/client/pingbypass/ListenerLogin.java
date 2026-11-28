package me.earth.earthhack.impl.modules.client.pingbypass;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;

final class ListenerLogin extends ModuleListener<PingBypassModule, PacketEvent.Receive<LoginSuccessS2CPacket>>
{
    public ListenerLogin(PingBypassModule module)
    {
        super(module, PacketEvent.Receive.class, LoginSuccessS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<LoginSuccessS2CPacket> event)
    {
        module.friendSerializer.clear();
        module.serializer.clear();
    }

}
