package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;

final class ListenerHeldItemChange extends
        ModuleListener<Packets, PacketEvent.Receive<UpdateSelectedSlotS2CPacket>>
{
    public ListenerHeldItemChange(Packets module)
    {
        super(module, PacketEvent.Receive.class, UpdateSelectedSlotS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<UpdateSelectedSlotS2CPacket> event)
    {
        if (module.noHandChange.getValue() && mc.player != null)
        {
            event.setCancelled(true);
            mc.execute(Locks.wrap(Locks.PLACE_SWITCH_LOCK, () ->
            {
                if (mc.player == null || mc.getNetworkHandler() == null)
                {
                    return;
                }

                int l = mc.player.getInventory().getSelectedSlot();
                if (l != event.getPacket().slot())
                {
                    mc.player.getInventory().setSelectedSlot(l);
                    mc.getNetworkHandler().getConnection().send(new UpdateSelectedSlotC2SPacket(l));
                }
            }));
        }
    }

}
