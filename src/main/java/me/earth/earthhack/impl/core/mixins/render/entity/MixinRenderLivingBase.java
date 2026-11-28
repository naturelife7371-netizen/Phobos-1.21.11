package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.event.events.render.RenderLayersEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.esp.ESP;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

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
    private static final ModuleCache<ESP> ESP_MODULE =
        Caches.getModule(ESP.class);

    @Shadow protected List<FeatureRenderer<?, ?>> features;

    private LivingEntity currentEntity;
    private LivingEntityRenderState currentState;
    private MatrixStack modelMatrices;
    private boolean skipModel;
    private boolean modelEventPosted;
    private boolean skipFeatures;

    @Shadow public abstract EntityModel getModel();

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
        if (ESP.isRendering || skipFeatures)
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
        // The inventory screen renders the player model in the GUI pass.
        // Legacy ESP/Chams only hooked world entity rendering; without this
        // guard they bind shaders and framebuffer state with no world context.
        if (!ModelRenderBridge.isAvailable())
        {
            return;
        }

        skipModel = false;
        modelEventPosted = false;
        skipFeatures = false;
        modelMatrices = null;
        currentState = state;

        // The second LivingEntityRenderer mixin used to own these hooks.
        // Keep the same PRE/POST RenderLayersEvent contract in this single
        // authoritative mixin so feature suppression and the model event
        // cannot disagree about which entity is being rendered.
        RenderLayersEvent layers = new RenderLayersEvent(
            (EntityRenderer<?, ?>) (Object) this,
            currentEntity,
            features,
            Stage.PRE);
        Bus.EVENT_BUS.post(layers);
        skipFeatures = layers.isCancelled();

        // ModelRenderEvent.Pre is posted from submitModelHook below. At HEAD
        // the vanilla model transforms (baseScale, head/body rotation and the
        // -1.501 Y offset) have not been applied yet, so drawing custom model
        // geometry here puts it at the wrong height and scale.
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
        if (!ModelRenderBridge.isAvailable())
        {
            return;
        }

        postModelPost(state);
        Bus.EVENT_BUS.post(new RenderLayersEvent(
            (EntityRenderer<?, ?>) (Object) this,
            currentEntity,
            features,
            Stage.POST));
        skipFeatures = false;

        currentState = null;
        modelMatrices = null;
        ModelRenderBridge.clearModelMatrices();
    }

    private void postModelPost(LivingEntityRenderState state)
    {
        if (!modelEventPosted)
        {
            return;
        }
        LivingEntityRenderer<?, ?, ?> renderer =
            (LivingEntityRenderer<?, ?, ?>) (Object) this;
        if (modelMatrices != null)
        {
            ModelRenderBridge.setModelMatrices(modelMatrices);
        }
        try
        {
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
        finally
        {
            ModelRenderBridge.clearModelMatrices();
        }
    }

    /** Skips only submitModel when ModelRenderEvent.Pre was cancelled. */
    @Redirect(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                     "submitModel(Lnet/minecraft/client/model/Model;" +
                     "Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;" +
                     "Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/" +
                     "texture/Sprite;ILnet/minecraft/client/render/command/" +
                     "ModelCommandRenderer$CrumblingOverlayCommand;)V"))
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void submitModelHook(OrderedRenderCommandQueue queue,
                                 Model model,
                                 Object renderState,
                                 MatrixStack matrices,
                                 RenderLayer layer,
                                 int light,
                                 int overlay,
                                 int color,
                                 Sprite sprite,
                                 int outlineColor,
                                 ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay)
    {
        if (!ModelRenderBridge.isAvailable())
        {
            queue.submitModel(model, renderState, matrices, layer, light, overlay,
                              color, sprite, outlineColor, crumblingOverlay);
            return;
        }

        if (!modelEventPosted)
        {
            modelEventPosted = true;
            modelMatrices = matrices;
            ModelRenderBridge.setModelMatrices(matrices);
            try
            {
                LivingEntityRenderer<?, ?, ?> renderer =
                    (LivingEntityRenderer<?, ?, ?>) (Object) this;
                LivingEntityRenderState state = currentState;
                ModelRenderEvent.Pre event = new ModelRenderEvent.Pre(
                    renderer,
                    currentEntity,
                    getModel(),
                    state == null ? 0.0F : state.limbSwingAnimationProgress,
                    state == null ? 0.0F : state.limbSwingAmplitude,
                    state == null ? 0.0F : state.age,
                    state == null ? 0.0F : state.relativeHeadYaw,
                    state == null ? 0.0F : state.pitch,
                    state == null ? 1.0F : state.baseScale * state.ageScale);
                Bus.EVENT_BUS.post(event);
                skipModel = event.isCancelled();
            }
            finally
            {
                ModelRenderBridge.clearModelMatrices();
            }
        }

        if (!skipModel)
        {
            queue.submitModel(model, renderState, matrices, layer, light, overlay,
                              color, sprite, outlineColor, crumblingOverlay);
        }
    }
}
