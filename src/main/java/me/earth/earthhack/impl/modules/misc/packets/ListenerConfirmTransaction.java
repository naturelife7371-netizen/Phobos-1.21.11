package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

final class ListenerConfirmTransaction extends ModuleListener<Packets,
        PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket>>
{
    public ListenerConfirmTransaction(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                -1000,
                ScreenHandlerSlotUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket> event)
    {
        if (!event.isCancelled()
                && module.fastTransactions.getValue()
                && mc.player != null)
        {
            ScreenHandlerSlotUpdateS2CPacket packet = event.getPacket();
            int syncId = packet.getSyncId();
            if ((syncId == 0
                    ? mc.player.playerScreenHandler
                    : mc.player.currentScreenHandler) != null)
            {
                event.setCancelled(true);
                mc.player.networkHandler.sendPacket(new ClickSlotC2SPacket(
                    syncId,
                    packet.getRevision(),
                    (short) packet.getSlot(),
                    (byte) 0,
                    SlotActionType.PICKUP,
                    new Int2ObjectOpenHashMap<>(),
                    ItemStackHash.EMPTY));
            }
        }
    }

}
