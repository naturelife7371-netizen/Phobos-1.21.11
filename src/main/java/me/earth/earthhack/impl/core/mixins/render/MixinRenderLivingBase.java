package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.render.RenderLayersEvent;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 1.21.11 port of the second LivingEntityRenderer mixin.
 *
 * <p>LayerRenderer became FeatureRenderer and renderLayers became the
 * render/shouldRenderFeatures pair. The event is still posted PRE/POST with
 * the same renderer, entity and feature list.</p>
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinRenderLivingBase
{
    @Shadow protected List<FeatureRenderer<?, ?>> features;

    private LivingEntity currentEntity;
    private boolean skipFeatures;

    @Inject(
        method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
        at = @At("HEAD"))
    public void updateCurrentEntity(LivingEntity entity,
                                    LivingEntityRenderState state,
                                    float tickDelta,
                                    CallbackInfo ci)
    {
        currentEntity = entity;
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD"))
    public void renderLayersPreHook(LivingEntityRenderState state,
                                    MatrixStack matrices,
                                    OrderedRenderCommandQueue queue,
                                    CameraRenderState cameraState,
                                    CallbackInfo ci)
    {
        RenderLayersEvent pre = new RenderLayersEvent(
            (EntityRenderer<?, ?>) (Object) this,
            currentEntity,
            features,
            Stage.PRE);
        Bus.EVENT_BUS.post(pre);
        skipFeatures = pre.isCancelled();
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("RETURN"))
    public void renderLayersPostHook(LivingEntityRenderState state,
                                     MatrixStack matrices,
                                     OrderedRenderCommandQueue queue,
                                     CameraRenderState cameraState,
                                     CallbackInfo ci)
    {
        RenderLayersEvent post = new RenderLayersEvent(
            (EntityRenderer<?, ?>) (Object) this,
            currentEntity,
            features,
            Stage.POST);
        Bus.EVENT_BUS.post(post);
        skipFeatures = false;
    }

    @Inject(method = "shouldRenderFeatures", at = @At("HEAD"),
            cancellable = true)
    public void shouldRenderFeaturesHook(LivingEntityRenderState state,
                                         CallbackInfoReturnable<Boolean> cir)
    {
        if (skipFeatures)
        {
            cir.setReturnValue(false);
        }
    }
}
