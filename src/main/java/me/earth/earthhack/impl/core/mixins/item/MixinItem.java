package me.earth.earthhack.impl.core.mixins.item;

import me.earth.earthhack.impl.core.ducks.item.IItemTool;

import net.minecraft.item.Item;
import net.minecraft.item.ToolMaterial;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Item.class)
public abstract class MixinItem implements IItemTool
{
    /**
     * Legacy Item.attackDamage/toolMaterial fields no longer exist in 1.21.11;
     * attack damage is an ItemStack data component and tool material lives on
     * the tool item classes. No remaining caller needs those values.
     */
    @Override
    public float getAttackDamage()
    {
        return 0.0f;
    }

    @Override
    public ToolMaterial getToolMaterial()
    {
        return null;
    }
}
