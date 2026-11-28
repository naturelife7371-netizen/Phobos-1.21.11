package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.modules.render.chams.Chams;
import me.earth.earthhack.impl.modules.render.chams.mode.ChamsMode;
import me.earth.earthhack.impl.modules.render.esp.ESP;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static me.earth.earthhack.impl.managers.Managers.ROTATION;

/**
 * 1.21.11 port of the old LivingEntityRenderer mixin.
 *
 * <p>doRender/renderModel/renderLayers/setBrightness were replaced by the
 * render-state based pipeline. Rotation overrides are applied to
 * LivingEntityRenderState, model events surround submitModel, and ESP layer
 * suppression uses hasLabel/shouldRenderFeatures. See PORT_MIXIN_RENDER_ENTITY.md.</p>
 */
@Mixin(LivingEntityRenderer.class)
public abstract class MixinRenderLivingBase
{
    private static final ModuleCache<Spectate> SPECTATE =
        Caches.getModule(Spectate.class);
    private static final ModuleCache<Chams> CHAMS =
        Caches.getModule(Chams.class);
    private static final ModuleCache<ESP> ESP_MODULE =
        Caches.getModule(ESP.class);

    private LivingEntity currentEntity;
    private boolean skipModel;
    private boolean modelEventPosted;

    @Shadow public abstract EntityModel getModel();

    @Shadow
    protected abstract RenderLayer getRenderLayer(
        LivingEntityRenderState state,
        boolean translucent,
        boolean invisible,
        boolean outline);

    private boolean isRotationEntity(LivingEntity entity)
    {
        return entity instanceof ClientPlayerEntity
            || SPECTATE.isEnabled()
                && entity == SPECTATE.returnIfPresent(Spectate::getFake, null);
    }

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

    /** Legacy doRender rotation override applied to the 1.21.11 render state. */
    @Inject(
        method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
        at = @At("RETURN"))
    public void doRenderHookReturn(LivingEntity entity,
                                   LivingEntityRenderState state,
                                   float tickDelta,
                                   CallbackInfo ci)
    {
        if (isRotationEntity(entity))
        {
            state.bodyYaw = ROTATION.getRenderYawOffset();
            state.relativeHeadYaw = MathHelper.wrapDegrees(
                ROTATION.getRotationYawHead() - state.bodyYaw);
            state.pitch = ROTATION.getRenderPitch();
        }
    }

    /** Legacy setBrightness hurtTime redirect. */
    @Redirect(
        method = "updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/LivingEntity;hurtTime:I"))
    public int hurtTimeHook(LivingEntity entity)
    {
        if (!ESP_MODULE.returnIfPresent(ESP::shouldHurt, false))
        {
            return 0;
        }
        return entity.hurtTime;
    }

    /** Legacy renderLayers HEAD cancel. */
    @Inject(method = "shouldRenderFeatures", at = @At("HEAD"),
            cancellable = true)
    public void renderLayersHook(LivingEntityRenderState state,
                                 CallbackInfoReturnable<Boolean> cir)
    {
        if (ESP.isRendering)
        {
            cir.setReturnValue(false);
        }
    }

    /** Legacy renderName HEAD cancel. */
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    public void renderNameHook(LivingEntity entity,
                               double squaredDistance,
                               CallbackInfoReturnable<Boolean> cir)
    {
        if (ESP.isRendering)
        {
            cir.setReturnValue(false);
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD"))
    public void doRender_Pre(LivingEntityRenderState state,
                             MatrixStack matrices,
                             OrderedRenderCommandQueue queue,
                             CameraRenderState cameraState,
                             CallbackInfo ci)
    {
        skipModel = false;
        modelEventPosted = false;

        if (currentEntity != null
                && CHAMS.returnIfPresent(
                    c -> c.isValid(currentEntity, ChamsMode.Normal), false))
        {
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(1.0f, -1100000.0f);
        }

        LivingEntityRenderer<?, ?, ?> renderer =
            (LivingEntityRenderer<?, ?, ?>) (Object) this;
        ModelRenderEvent.Pre event = new ModelRenderEvent.Pre(
            renderer,
            currentEntity,
            getModel(),
            state.limbSwingAnimationProgress,
            state.limbSwingAmplitude,
            state.age,
            state.relativeHeadYaw,
            state.pitch,
            state.baseScale * state.ageScale);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            postModelPost(state);
            skipModel = true;
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("RETURN"))
    public void doRender_Post(LivingEntityRenderState state,
                              MatrixStack matrices,
                              OrderedRenderCommandQueue queue,
                              CameraRenderState cameraState,
                              CallbackInfo ci)
    {
        postModelPost(state);

        if (currentEntity != null
                && CHAMS.returnIfPresent(
                    c -> c.isValid(currentEntity, ChamsMode.Normal), false))
        {
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(1.0f, 1100000.0f);
        }
    }

    private void postModelPost(LivingEntityRenderState state)
    {
        if (modelEventPosted)
        {
            return;
        }
        modelEventPosted = true;
        LivingEntityRenderer<?, ?, ?> renderer =
            (LivingEntityRenderer<?, ?, ?>) (Object) this;
        Bus.EVENT_BUS.post(new ModelRenderEvent.Post(
            renderer,
            currentEntity,
            getModel(),
            state.limbSwingAnimationProgress,
            state.limbSwingAmplitude,
            state.age,
            state.relativeHeadYaw,
            state.pitch,
            state.baseScale * state.ageScale));
    }

    /** Skips only submitModel when ModelRenderEvent.Pre was cancelled. */
    @Redirect(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/LivingEntityRenderer;" +
                     "getRenderLayer(Lnet/minecraft/client/render/entity/state/" +
                     "LivingEntityRenderState;ZZZ)Lnet/minecraft/client/render/" +
                     "RenderLayer;"))
    public RenderLayer getRenderLayerHook(LivingEntityRenderer<?, ?, ?> renderer,
                                          LivingEntityRenderState state,
                                          boolean translucent,
                                          boolean invisible,
                                          boolean outline)
    {
        if (skipModel)
        {
            return null;
        }
        return getRenderLayer(state, translucent, invisible, outline);
    }
}
