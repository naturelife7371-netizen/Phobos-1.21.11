package me.earth.earthhack.impl.modules.combat.autocrystal;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

final class ListenerBlockMulti extends ModuleListener<AutoCrystal,
        PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerBlockMulti(AutoCrystal module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        if ((module.multiThread.getValue() || module.mainThreadThreads.getValue())
                && module.blockChangeThread.getValue())
        {
            ChunkDeltaUpdateS2CPacket packet = event.getPacket();
            event.addPostEvent(() ->
            {
                if (mc.world == null || mc.player == null)
                {
                    return;
                }

                boolean[] started = { false };
                packet.visitUpdates((pos, state) ->
                {
                    if (!started[0] && state.isAir()
                            && HelperUtil.validChange(pos,
                                                      new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers())))
                    {
                        module.threadHelper.startThread();
                        started[0] = true;
                    }
                });
            });
        }
    }

}
