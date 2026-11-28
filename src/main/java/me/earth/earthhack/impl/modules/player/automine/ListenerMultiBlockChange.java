package me.earth.earthhack.impl.modules.player.automine;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerMultiBlockChange extends
        ModuleListener<AutoMine, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerMultiBlockChange(AutoMine module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        if (!module.resetOnPacket.getValue())
        {
            return;
        }

        ChunkDeltaUpdateS2CPacket packet = event.getPacket();
        mc.execute(() ->
        {
            if (module.constellation == null)
            {
                return;
            }

            boolean[] affected = { false };
            packet.visitUpdates((pos, state) ->
            {
                if (affected[0])
                {
                    return;
                }

                if (module.constellation.isAffected(pos, state))
                {
                    module.constellation = null;
                    affected[0] = true;
                }
            });
        });
    }
}
