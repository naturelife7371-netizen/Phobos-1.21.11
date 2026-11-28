package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.impl.modules.render.esp.ESP;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.AbstractMinecartEntityRenderer;
import net.minecraft.client.render.entity.state.MinecartEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * renderCartContents was folded into the abstract minecart renderer in
 * 1.21.11. Targeting the shared parent keeps the legacy ESP suppression for
 * every minecart variant.
 */
@Mixin(AbstractMinecartEntityRenderer.class)
public abstract class MixinRenderMinecart
{
    @Inject(
        method = "renderBlock(Lnet/minecraft/client/render/entity/state/" +
                 "MinecartEntityRenderState;Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V",
        at = @At("HEAD"),
        cancellable = true)
    protected void renderCartContentsHook(MinecartEntityRenderState state,
                                          BlockState blockState,
                                          MatrixStack matrices,
                                          OrderedRenderCommandQueue queue,
                                          int light,
                                          CallbackInfo info)
    {
        if (ESP.isRendering)
        {
            info.cancel();
        }
    }
}
