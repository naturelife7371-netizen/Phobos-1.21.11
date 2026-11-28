package me.earth.earthhack.impl.modules.combat.autoarmor.util;

import net.minecraft.entity.EquipmentSlot;

public class SingleMendingSlot
{
    private final EquipmentSlot slot;
    private boolean blocked;

    public SingleMendingSlot(EquipmentSlot slot)
    {
        this.slot = slot;
    }

    public EquipmentSlot getSlot()
    {
        return slot;
    }

    public boolean isBlocked()
    {
        return blocked;
    }

    public void setBlocked(boolean blocked)
    {
        this.blocked = blocked;
    }

}
