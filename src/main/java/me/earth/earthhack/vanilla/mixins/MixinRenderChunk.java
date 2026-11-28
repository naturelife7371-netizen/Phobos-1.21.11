package me.earth.earthhack.vanilla.mixins;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.vanilla.BlockLayerOverride;
import me.earth.earthhack.impl.event.events.render.BlockLayerEvent;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BlockRenderLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(net.minecraft.client.render.chunk.SectionBuilder.class)
public abstract class MixinRenderChunk
{
    @Redirect(
        method = "build(Lnet/minecraft/util/math/ChunkSectionPos;" +
                 "Lnet/minecraft/client/render/chunk/ChunkRendererRegion;" +
                 "Lcom/mojang/blaze3d/systems/VertexSorter;" +
                 "Lnet/minecraft/client/render/chunk/BlockBufferAllocatorStorage;)" +
                 "Lnet/minecraft/client/render/chunk/SectionBuilder$RenderData;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/BlockRenderLayers;getBlockLayer(Lnet/minecraft/block/BlockState;)Lnet/minecraft/client/render/BlockRenderLayer;"))
    private static BlockRenderLayer getRenderLayerHook(BlockState state)
    {
        BlockLayerEvent event = new BlockLayerEvent(state.getBlock());
        Bus.EVENT_BUS.post(event);
        if (event.getLayer() != null)
        {
            BlockRenderLayer override = BlockLayerOverride.fromEvent(
                    event.getLayer());
            if (override != null)
            {
                return override;
            }
        }

        return BlockLayerOverride.original(state);
    }

}
