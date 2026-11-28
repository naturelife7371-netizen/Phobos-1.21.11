package me.earth.earthhack.impl.event.events.render;

import net.minecraft.block.Block;
import net.minecraft.client.render.RenderLayer;

public class BlockLayerEvent
{
    private RenderLayer layer = null;
    private final Block block;

    public BlockLayerEvent(Block block)
    {
        this.block = block;
    }

    public void setLayer(RenderLayer layer)
    {
        this.layer = layer;
    }

    public RenderLayer getLayer()
    {
        return this.layer;
    }

    public Block getBlock()
    {
        return block;
    }

}
