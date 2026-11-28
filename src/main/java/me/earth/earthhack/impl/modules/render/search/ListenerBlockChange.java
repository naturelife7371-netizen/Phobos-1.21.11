package me.earth.earthhack.impl.modules.render.search;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;

final class ListenerBlockChange extends
        ModuleListener<Search, PacketEvent.Receive<BlockUpdateS2CPacket>>
{
    public ListenerBlockChange(Search module)
    {
        super(module, PacketEvent.Receive.class, BlockUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<BlockUpdateS2CPacket> event)
    {
        if (module.remove.getValue())
        {
            BlockState state = event.getPacket().getState();
            if (state.isAir()
                    || !module.isValid(state.getBlock().getName().getString()))
            {
                module.toRender.remove(event.getPacket().getPos());
            }
        }
    }

}
