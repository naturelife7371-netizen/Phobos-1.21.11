package me.earth.earthhack.impl.core.ducks.entity;

import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

/**
 * Duck interface for {@link net.minecraft.block.entity.ShulkerBoxBlockEntity}.
 */
public interface ITileEntityShulkerBox
{
    DefaultedList<ItemStack> getItems();
}
