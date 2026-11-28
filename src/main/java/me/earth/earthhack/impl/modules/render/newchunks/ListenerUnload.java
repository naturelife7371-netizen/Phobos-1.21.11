package me.earth.earthhack.impl.modules.render.newchunks;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.UnloadChunkS2CPacket;

final class ListenerUnload extends
        ModuleListener<NewChunks, PacketEvent.Receive<UnloadChunkS2CPacket>>
{
    public ListenerUnload(NewChunks module)
    {
        super(module, PacketEvent.Receive.class, UnloadChunkS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<UnloadChunkS2CPacket> event)
    {

    }

}
