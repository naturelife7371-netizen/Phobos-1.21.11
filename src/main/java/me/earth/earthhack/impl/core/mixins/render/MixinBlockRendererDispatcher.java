package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.BlockRenderEvent;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(BlockRenderManager.class)
public abstract class MixinBlockRendererDispatcher
{
    @Inject(method = "renderBlock", at = @At("HEAD"))
    public void renderBlockHook(BlockState state,
                                 BlockPos pos,
                                 BlockRenderView world,
                                 MatrixStack matrices,
                                 VertexConsumer vertexConsumer,
                                 boolean cull,
                                 List<BlockModelPart> parts,
                                 CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new BlockRenderEvent(pos, state));
    }
}
