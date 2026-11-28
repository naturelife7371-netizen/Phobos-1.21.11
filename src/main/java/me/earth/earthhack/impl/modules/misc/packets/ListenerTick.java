package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.misc.packets.util.BookCrashMode;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

final class ListenerTick extends ModuleListener<Packets, TickEvent>
{
    public ListenerTick(Packets module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (!event.isSafe())
        {
            module.stateMap.clear();
            return;
        }

        if (!module.crashing.get()
                && module.bookCrash.getValue() != BookCrashMode.None)
        {
            module.startCrash();
        }

        for (int i = 0; i < module.offhandCrashes.getValue(); i++)
        {
            mc.player.networkHandler.getConnection().send(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.SWAP_ITEM_WITH_OFFHAND,
                    BlockPos.ORIGIN,
                    Direction.UP));
        }
    }

}