package me.earth.earthhack.impl.event.events.misc;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.slot.SlotActionType;

public class PreSlotClickEvent extends WindowClickEvent
{
    private final short id;

    public PreSlotClickEvent(int windowId, int slotId, int mouseButton, SlotActionType type, PlayerEntity player, short id)
    {
        super(windowId, slotId, mouseButton, type, player);
        this.id = id;
    }

    public short getId()
    {
        return id;
    }

}
