package me.earth.earthhack.impl.event.events.misc;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class EatEvent
{
    private final ItemStack stack;
    private final LivingEntity entity;

    public EatEvent(ItemStack stack, LivingEntity entity)
    {
        this.stack = stack;
        this.entity = entity;
    }

    public ItemStack getStack()
    {
        return stack;
    }

    public LivingEntity getEntity()
    {
        return entity;
    }

}
