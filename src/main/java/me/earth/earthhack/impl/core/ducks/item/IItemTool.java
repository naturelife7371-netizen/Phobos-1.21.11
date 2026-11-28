package me.earth.earthhack.impl.core.ducks.item;

import net.minecraft.item.ToolMaterial;

public interface IItemTool
{
    float getAttackDamage();

    ToolMaterial getToolMaterial();

}
