package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.impl.core.ducks.render.entity.IRenderEnderCrystal;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.hook.EnderCrystalModelHooks;
import me.earth.earthhack.impl.core.util.RenderManagerHooks;
import me.earth.earthhack.impl.event.events.render.CrystalRenderEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.crystalscale.CrystalScale;
import me.earth.earthhack.impl.util.animation.TimeAnimation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalEntityRenderer.class)
public abstract class MixinRenderEnderCrystal implements IRenderEnderCrystal
{
    private static final ModuleCache<CrystalScale> SCALE =
        Caches.getModule(CrystalScale.class);

    @Shadow
    private EndCrystalEntityModel model;

    /**
     * 1.21.11 uses one model instead of the old with-base/no-base pair; the
     * base is hidden through {@code EndCrystalEntityRenderState.baseVisible}.
     */
    @Override
    public Model getModelEnderCrystal()
    {
        return this.model;
    }

    @Override
    public Model getModelEnderCrystalNoBase()
    {
        return this.model;
    }

    private float scale;
    private boolean scaleApplied;
    private EndCrystalEntity currentEntity;
    private EndCrystalEntityRenderState currentState;
    private MatrixStack modelMatrices;
    private boolean skipModel;
    private boolean modelEventPosted;

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD"),
        cancellable = true)
    private void preRenderHook(EndCrystalEntityRenderState state,
                               MatrixStack matrices,
                               OrderedRenderCommandQueue queue,
                               CameraRenderState cameraState,
                               CallbackInfo ci)
    {
        EndCrystalEntity entity =
            (EndCrystalEntity) RenderManagerHooks.entityFor(state);
        if (entity == null)
        {
            return;
        }

        EnderCrystalModelHooks.register(model);
        currentEntity = entity;
        currentState = state;
        skipModel = false;
        modelEventPosted = false;
        modelMatrices = null;

        float partialTicks = RenderAdapter.partialTicks();
        if (SCALE.isEnabled())
        {
            CrystalScale module = SCALE.get();
            scale = module.animate.getValue()
                ? (float) (module.scaleMap.containsKey(entity.getId())
                    ? module.scaleMap.get(entity.getId()).getCurrent()
                    : 0.1F)
                : module.scale.getValue();

            TimeAnimation animation = module.scaleMap.get(entity.getId());
            if (animation != null)
            {
                animation.add(partialTicks);
            }

            matrices.scale(scale, scale, scale);
            scaleApplied = true;
        }

        // CrystalRenderEvent.Pre is posted from submitModelHook, where the
        // vanilla 2x scale and -0.5 Y offset are already on the stack. Posting
        // here drew Chams/ESP at half scale and half a block too high.
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("TAIL"))
    private void postRenderHook(EndCrystalEntityRenderState state,
                                MatrixStack matrices,
                                OrderedRenderCommandQueue queue,
                                CameraRenderState cameraState,
                                CallbackInfo ci)
    {
        EndCrystalEntity entity =
            (EndCrystalEntity) RenderManagerHooks.entityFor(state);
        if (entity == null)
        {
            return;
        }

        float partialTicks = RenderAdapter.partialTicks();
        if (modelMatrices != null)
        {
            ModelRenderBridge.setModelMatrices(modelMatrices);
        }
        try
        {
            Bus.EVENT_BUS.post(new CrystalRenderEvent.Post(
                (EndCrystalEntityRenderer) (Object) this, entity, model,
                0.0F, partialTicks * 3.0F, state.age * 0.2F,
                0.0F, 0.0F, 0.0625F));
        }
        finally
        {
            ModelRenderBridge.clearModelMatrices();
        }
        restoreScale(matrices);
        currentEntity = null;
        currentState = null;
        modelMatrices = null;
    }

    /** Posts the crystal model event with the fully transformed pose. */
    @Redirect(
        method = "render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;" +
                     "submitModel(Lnet/minecraft/client/model/Model;" +
                     "Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;" +
                     "Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/" +
                     "render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"))
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void submitModelHook(OrderedRenderCommandQueue queue,
                                 Model model,
                                 Object renderState,
                                 MatrixStack matrices,
                                 RenderLayer layer,
                                 int light,
                                 int overlay,
                                 int color,
                                 ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay)
    {
        if (!ModelRenderBridge.isAvailable())
        {
            queue.submitModel(model, renderState, matrices, layer, light,
                              overlay, color, crumblingOverlay);
            return;
        }

        if (!modelEventPosted)
        {
            modelEventPosted = true;
            modelMatrices = matrices;
            ModelRenderBridge.setModelMatrices(matrices);
            try
            {
                EndCrystalEntityRenderer renderer =
                    (EndCrystalEntityRenderer) (Object) this;
                EndCrystalEntityRenderState state = currentState;
                CrystalRenderEvent.Pre pre = new CrystalRenderEvent.Pre(
                    renderer, currentEntity, this.model, 0.0F,
                    RenderAdapter.partialTicks() * 3.0F,
                    state == null ? 0.0F : state.age * 0.2F,
                    0.0F, 0.0F, 0.0625F);
                Bus.EVENT_BUS.post(pre);
                skipModel = pre.isCancelled();
            }
            finally
            {
                ModelRenderBridge.clearModelMatrices();
            }
        }

        if (!skipModel)
        {
            queue.submitModel(model, renderState, matrices, layer, light,
                              overlay, color, crumblingOverlay);
        }
    }

    private void restoreScale(MatrixStack matrices)
    {
        if (scaleApplied && scale != 0.0F)
        {
            float inverse = 1.0F / scale;
            matrices.scale(inverse, inverse, inverse);
        }
        scaleApplied = false;
    }
}
