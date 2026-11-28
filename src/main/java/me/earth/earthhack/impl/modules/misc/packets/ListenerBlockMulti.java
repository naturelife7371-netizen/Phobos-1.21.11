package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerBlockMulti extends
        ModuleListener<Packets, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerBlockMulti(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        if (module.fastBlockStates.getValue())
        {
            ChunkDeltaUpdateS2CPacket p = event.getPacket();
            p.visitUpdates(module.stateMap::put);

            mc.execute(() -> p.visitUpdates(
                (pos, state) -> module.stateMap.remove(pos)));
        }
    }

}

