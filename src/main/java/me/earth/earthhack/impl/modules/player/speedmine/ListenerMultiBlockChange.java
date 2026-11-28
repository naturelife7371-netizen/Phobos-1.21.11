package me.earth.earthhack.impl.modules.player.speedmine;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.player.speedmine.mode.MineMode;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerMultiBlockChange extends
        ModuleListener<Speedmine, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerMultiBlockChange(Speedmine module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        ChunkDeltaUpdateS2CPacket packet = event.getPacket();
        if (module.mode.getValue() == MineMode.Fast)
        {
            packet.visitUpdates((pos, state) ->
                    module.fastHelper.onBlockChange(pos, state));
            return;
        }

        if ((module.mode.getValue() != MineMode.Smart || module.sentPacket)
                && module.mode.getValue() != MineMode.Instant
                && module.mode.getValue() != MineMode.Civ)
        {
            packet.visitUpdates((pos, state) ->
            {
                if (pos.equals(module.pos) && state.getBlock() == Blocks.AIR)
                {
                    mc.execute(module::reset);
                }
            });
        }
    }

}
