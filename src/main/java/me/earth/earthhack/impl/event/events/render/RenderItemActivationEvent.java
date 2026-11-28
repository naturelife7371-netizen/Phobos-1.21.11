package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Event;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;

public class RenderItemActivationEvent extends Event
{

    private ItemRenderer renderItem;
    private final ItemStack stack;
    private final ItemDisplayContext type;

    public RenderItemActivationEvent(ItemRenderer renderItem, ItemStack stack, ItemDisplayContext type)
    {
        this.renderItem = renderItem;
        this.stack = stack;
        this.type = type;
    }

    public ItemStack getStack()
    {
        return stack;
    }

    public ItemDisplayContext getType()
    {
        return type;
    }

    public ItemRenderer getRenderItem()
    {
        return renderItem;
    }

}
