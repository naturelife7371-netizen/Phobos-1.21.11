package me.earth.earthhack.impl.modules.combat.antisurround;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerBlockMulti extends ModuleListener<AntiSurround,
        PacketEvent.Post<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerBlockMulti(AntiSurround module)
    {
        super(module, PacketEvent.Post.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Post<ChunkDeltaUpdateS2CPacket> event)
    {
        if (!module.async.getValue()
            || module.active.get()
            || mc.player == null
            || module.holdingCheck())
        {
            return;
        }

        final boolean[] broken = { false };
        event.getPacket().visitUpdates((pos, state) ->
        {
            if (!broken[0] && state.isReplaceable()
                    && module.onBlockBreak(pos,
                                           Managers.ENTITIES.getPlayers(),
                                           Managers.ENTITIES.getEntities()))
            {
                broken[0] = true;
            }
        });
    }

}
