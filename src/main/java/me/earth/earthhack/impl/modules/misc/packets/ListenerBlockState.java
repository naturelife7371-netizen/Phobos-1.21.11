package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;

final class ListenerBlockState extends
        ModuleListener<Packets, PacketEvent.Receive<BlockUpdateS2CPacket>>
{
    public ListenerBlockState(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                BlockUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<BlockUpdateS2CPacket> event)
    {
        if (module.fastBlockStates.getValue())
        {
            BlockUpdateS2CPacket p = event.getPacket();
            module.stateMap.put(p.getPos(), p.getState());
            mc.execute(() ->
            {
                module.stateMap.remove(p.getPos());
            });
        }
    }

}
