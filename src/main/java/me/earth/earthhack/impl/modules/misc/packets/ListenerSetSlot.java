package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.item.ItemGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

final class ListenerSetSlot extends
        ModuleListener<Packets, PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket>>
{
    public ListenerSetSlot(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                ScreenHandlerSlotUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ScreenHandlerSlotUpdateS2CPacket> event)
    {
        if (!module.fastSetSlot.getValue() || event.isCancelled())
        {
            return;
        }

        PlayerEntity player = mc.player;
        if (player == null)
        {
            return;
        }

        int slot        = event.getPacket().getSlot();
        int id          = event.getPacket().getSyncId();
        ItemStack stack = event.getPacket().getStack();

        if (id == -1)
        {
            Locks.acquire(Locks.WINDOW_CLICK_LOCK, () ->
                player.currentScreenHandler.setCursorStack(stack));
        }
        else if (id == -2)
        {
            Locks.acquire(Locks.WINDOW_CLICK_LOCK, () ->
                player.playerScreenHandler.setStackInSlot(event.getPacket().getRevision(), slot, stack));
        }
        else
        {
            Locks.acquire(Locks.WINDOW_CLICK_LOCK, () ->
            {
                boolean badTab = false;
                Screen current = mc.currentScreen;
                if (current instanceof CreativeInventoryScreen)
                {
                    CreativeInventoryScreen creative =
                            (CreativeInventoryScreen) current;
                    badTab = !creative.isInventoryTabSelected();
                }

                if (id == 0 && slot >= 36 && slot < 45)
                {
                    if (!stack.isEmpty())
                    {
                        ItemStack inSlot = InventoryUtil.get(slot);
                        if (inSlot.isEmpty()
                                || inSlot.getCount() < stack.getCount())
                        {
                            stack.setBobbingAnimationTime(5);
                        }
                    }

                    player.playerScreenHandler.setStackInSlot(event.getPacket().getRevision(), slot, stack);
                    return;
                }

                ScreenHandler container = player.currentScreenHandler;
                if (id == container.syncId && (id != 0 || !badTab))
                {
                    container.setStackInSlot(event.getPacket().getRevision(), slot, stack);
                }
            });
        }
    }

}
