package me.earth.earthhack.impl.modules.render.search;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerMultiBlockChange extends
        ModuleListener<Search, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerMultiBlockChange(Search module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        if (module.remove.getValue())
        {
            event.getPacket().visitUpdates((pos, state) -> {
                if (state.isAir()
                        || !module.isValid(state.getBlock().getName().getString()))
                {
                    module.toRender.remove(pos);
                }
            });
        }
    }

}
