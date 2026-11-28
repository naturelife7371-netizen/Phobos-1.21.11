package me.earth.earthhack.impl.modules.combat.pistonaura;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerMultiBlockChange extends
        ModuleListener<PistonAura, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerMultiBlockChange(PistonAura module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        if (!module.multiChange.getValue())
        {
            return;
        }

        mc.execute(() ->
        {
            if (module.current != null)
            {
                ChunkDeltaUpdateS2CPacket packet = event.getPacket();
                                packet.visitUpdates((pos, state) ->
                {
                    if (module.checkUpdate(pos,
                                           state,
                                           module.current.getRedstonePos(),
                                           Blocks.REDSTONE_BLOCK,
                                           Blocks.REDSTONE_TORCH)
                         || module.checkUpdate(pos,
                                               state,
                                               module.current.getPistonPos(),
                                               Blocks.PISTON,
                                               Blocks.STICKY_PISTON))
                    {
                        module.current.setValid(false);
                    }
                });
            }
        });
    }

}
