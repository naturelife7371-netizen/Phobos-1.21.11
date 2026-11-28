package me.earth.earthhack.impl.event.events.render;

import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class BlockRenderEvent
{
    private final BlockPos pos;
    private final BlockState state;

    public BlockRenderEvent(BlockPos pos, BlockState state)
    {
        this.pos   = pos;
        this.state = state;
    }

    public BlockPos getPos()
    {
        return pos;
    }

    public BlockState getState()
    {
        return state;
    }

}
