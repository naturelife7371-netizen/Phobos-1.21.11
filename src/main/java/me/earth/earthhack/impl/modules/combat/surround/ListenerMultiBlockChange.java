package me.earth.earthhack.impl.modules.combat.surround;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerMultiBlockChange extends
        ModuleListener<Surround, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerMultiBlockChange(Surround module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        ChunkDeltaUpdateS2CPacket packet = event.getPacket();
        event.addPostEvent(() ->
        {
            boolean[] instant = { false };
            packet.visitUpdates((pos, state) ->
            {
                if (module.targets.contains(pos))
                {
                    if (state.getBlock() == Blocks.AIR)
                    {
                        module.confirmed.remove(pos);
                        if (module.shouldInstant(false) && !instant[0])
                        {
                            instant[0] = true;
                            ListenerMotion.start(module);
                        }
                    }
                    else if (!state.isReplaceable())
                    {
                        module.confirmed.add(pos);
                    }
                }
            });
        });
    }

}
