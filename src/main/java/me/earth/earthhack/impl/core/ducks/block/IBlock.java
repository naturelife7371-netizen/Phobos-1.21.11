package me.earth.earthhack.impl.core.ducks.block;

import net.minecraft.block.BlockState;

public interface IBlock
{
    void setHarvestLevelNonForge(String toolClass, int level);

    String getHarvestToolNonForge(BlockState state);

    int getHarvestLevelNonForge(BlockState state);

    /**
     * Overrides the value returned by {@code Block.getSlipperiness()}.
     *
     * @param slipperiness the slipperiness to use
     */
    void setSlipperiness(float slipperiness);

}
