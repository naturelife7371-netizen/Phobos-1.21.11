package me.earth.earthhack.impl.util.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;

/**
 * ... == would suffice probably
 */
public class ItemUtil
{
    public static boolean isThrowable(Item item)
    {
        return item == Items.ENDER_PEARL
                || item == Items.EXPERIENCE_BOTTLE
                || item == Items.SNOWBALL
                || item == Items.EGG
                || item == Items.SPLASH_POTION
                || item == Items.LINGERING_POTION
                || item == Items.FISHING_ROD;
    }

    public static boolean areSame(Block block1, Block block2)
    {
        return Registries.BLOCK.getRawId(block1)
                == Registries.BLOCK.getRawId(block2);
    }

    public static boolean areSame(Item item1, Item item2)
    {
        return Registries.ITEM.getRawId(item1)
                == Registries.ITEM.getRawId(item2);
    }

    public static boolean areSame(Block block, Item item)
    {
        return item instanceof BlockItem
                && areSame(block, ((BlockItem) item).getBlock());
    }

    public static boolean areSame(ItemStack stack, Block block)
    {
        if (stack == null)
        {
            return false;
        }

        if (block == Blocks.AIR && stack.isEmpty())
        {
            return true;
        }

        return areSame(block, stack.getItem());
    }

    public static boolean areSame(ItemStack stack, Item item)
    {
        return stack != null && areSame(stack.getItem(), item);
    }

}
