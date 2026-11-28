package me.earth.earthhack.vanilla.mixins;

import net.minecraft.block.BlockState;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.client.render.BlockRenderLayers;
import net.minecraft.client.render.RenderLayer;

/** Helper outside the woven target class so redirects never call themselves. */
public final class BlockLayerOverride
{
    private BlockLayerOverride()
    {
    }

    public static BlockRenderLayer original(BlockState state)
    {
        return BlockRenderLayers.getBlockLayer(state);
    }

    public static BlockRenderLayer fromEvent(RenderLayer layer)
    {
        if (layer == null)
        {
            return null;
        }

        for (BlockRenderLayer candidate : BlockRenderLayer.values())
        {
            if (layer.getRenderPipeline() == candidate.getPipeline())
            {
                return candidate;
            }
        }

        return null;
    }

}
