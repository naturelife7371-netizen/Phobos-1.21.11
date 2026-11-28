package me.earth.earthhack.impl.event.events.misc;

import me.earth.earthhack.api.event.events.Event;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.item.ItemStack;

public class WindowClickEvent extends Event {
    private final int windowId, slotId, mouseButton;
    private final SlotActionType type;
    private final PlayerEntity player;
    private ItemStack stack = ItemStack.EMPTY;

    public WindowClickEvent(int windowId, int slotId, int mouseButton,
                            SlotActionType type,
                            PlayerEntity player)
    {
        this.windowId = windowId;
        this.slotId = slotId;
        this.mouseButton = mouseButton;
        this.type = type;
        this.player = player;
    }

    public int getWindowId()
    {
        return windowId;
    }

    public int getSlotId()
    {
        return slotId;
    }

    public int getMouseButton()
    {
        return mouseButton;
    }

    public SlotActionType getType()
    {
        return type;
    }

    public PlayerEntity getPlayer()
    {
        return player;
    }

    public ItemStack getStack()
    {
        return stack;
    }

    public void setStack(ItemStack stack)
    {
        this.stack = stack;
    }
}
