package me.earth.earthhack.impl.modules.render.newchunks;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.newchunks.util.ChunkData;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;

final class ListenerChunkData extends
        ModuleListener<NewChunks, PacketEvent.Receive<ChunkDataS2CPacket>>
{
    public ListenerChunkData(NewChunks module)
    {
        super(module, PacketEvent.Receive.class, ChunkDataS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDataS2CPacket> event)
    {
        ChunkDataS2CPacket p = event.getPacket();
        if (p.getLightData().getInitedSky().isEmpty())
        {
            ChunkData data = new ChunkData(p.getChunkX(), p.getChunkZ());
            module.data.add(data);
        }
    }

}
