package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.nointerp.NoInterp;
import me.earth.earthhack.impl.modules.render.esp.ESP;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.21.11 replaced doRenderShadowAndFire/renderLivingLabel/renderLeash with
 * render-state submission. The same ESP and NoInterp behaviour is applied to
 * those submissions.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinRender
{
    private static final ModuleCache<NoInterp> NOINTERP =
            Caches.getModule(NoInterp.class);

    @Inject(
        method = "updateShadow(Lnet/minecraft/entity/Entity;" +
                 "Lnet/minecraft/client/render/entity/state/EntityRenderState;)V",
        at = @At("HEAD"),
        cancellable = true)
    protected void updateShadowHook(Entity entity,
                                    EntityRenderState state,
                                    CallbackInfo ci)
    {
        if (ESP.isRendering)
        {
            ci.cancel();
        }
    }

    @Inject(
        method = "renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/" +
                 "EntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                 "Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD"),
        cancellable = true)
    protected void renderLabelIfPresentHook(EntityRenderState state,
                                            MatrixStack matrices,
                                            OrderedRenderCommandQueue queue,
                                            CameraRenderState cameraState,
                                            CallbackInfo ci)
    {
        if (ESP.isRendering)
        {
            ci.cancel();
        }
    }

    /** Legacy renderLeash HEAD cancel, now applied to leash submission. */
    @Redirect(
        method = "render(Lnet/minecraft/client/render/entity/state/" +
                 "EntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;" +
                 "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                 "Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/" +
                     "OrderedRenderCommandQueue;submitLeash(" +
                     "Lnet/minecraft/client/util/math/MatrixStack;" +
                     "Lnet/minecraft/client/render/entity/state/" +
                     "EntityRenderState$LeashData;)V"))
    protected void submitLeashHook(OrderedRenderCommandQueue queue,
                                   MatrixStack matrices,
                                   EntityRenderState.LeashData data)
    {
        if (!ESP.isRendering)
        {
            queue.submitLeash(matrices, data);
        }
    }

    /**
     * Legacy Entity.posX/Y/Z redirects in renderLeash. 1.21.11 derives both
     * ends of the leash from these two calls while building render state.
     */
    @Redirect(
        method = "updateRenderState(Lnet/minecraft/entity/Entity;" +
                 "Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getLerpedPos(F)" +
                     "Lnet/minecraft/util/math/Vec3d;"))
    protected Vec3d getLerpedPosHook(Entity entity, float tickDelta)
    {
        return noInterp(entity, entity.getLerpedPos(tickDelta));
    }

    @Redirect(
        method = "updateRenderState(Lnet/minecraft/entity/Entity;" +
                 "Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getLeashPos(F)" +
                     "Lnet/minecraft/util/math/Vec3d;"))
    protected Vec3d getLeashPosHook(Entity entity, float tickDelta)
    {
        return noInterp(entity, entity.getLeashPos(tickDelta));
    }

    private static Vec3d noInterp(Entity entity, Vec3d original)
    {
        if (original == null)
        {
            return original;
        }

        return new Vec3d(NoInterp.noInterpX(NOINTERP.get(), entity),
                         NoInterp.noInterpY(NOINTERP.get(), entity),
                         NoInterp.noInterpZ(NOINTERP.get(), entity));
    }
}
