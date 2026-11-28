package me.earth.earthhack.impl.modules.combat.autoarmor;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.combat.autoarmor.util.DesyncClick;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

final class ListenerSetSlot extends
        ModuleListener<AutoArmor, PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket>>
{
    public ListenerSetSlot(AutoArmor module)
    {
        super(module, PacketEvent.Receive.class, ScreenHandlerSlotUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket> event)
    {
        ScreenHandlerSlotUpdateS2CPacket packet = event.getPacket();
        if (!module.noDuraDesync.getValue()
            || event.isCancelled()
            || packet.getSyncId() != 0
            || packet.getSlot() < 5
            || packet.getSlot() > 8)
        {
            return;
        }

        event.setCancelled(true);
        mc.execute(() ->
        {
            if (mc.player == null)
            {
                return;
            }

            DesyncClick click = module.desyncMap.get(packet.getSlot());
            if (click == null
                    || System.currentTimeMillis() - click.getTimeStamp()
                                > module.removeTime.getValue())
            {
                packet.apply(mc.player.networkHandler);
            }
            else
            {
                ItemStack stack = InventoryUtil.get(packet.getSlot());
                if (InventoryUtil.equals(stack, packet.getStack()))
                {
                    packet.apply(mc.player.networkHandler);
                    return;
                }

                ItemStack drag = mc.player.currentScreenHandler.getCursorStack();
                if (InventoryUtil.equals(drag, packet.getStack()))
                {
                    mc.player.currentScreenHandler.setCursorStack(packet.getStack());
                    return;
                }

                int slot = click.getClick().getTarget();
                if (slot > 0 && slot < 45)
                {
                    stack = InventoryUtil.get(slot);
                    if (InventoryUtil.equals(stack, packet.getStack()))
                    {
                        InventoryUtil.put(slot, packet.getStack());
                    }
                }
            }
        });
    }

}