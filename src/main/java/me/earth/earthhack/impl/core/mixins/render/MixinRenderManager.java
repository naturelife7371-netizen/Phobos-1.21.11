package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.ducks.render.IRenderManager;
import me.earth.earthhack.impl.core.util.RenderManagerHooks;
import me.earth.earthhack.impl.event.events.render.RenderEntityEvent;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(EntityRenderManager.class)
public abstract class MixinRenderManager implements IRenderManager
{
    @Override
    public double getRenderPosX()
    {
        return RenderAdapter.renderPosX();
    }

    @Override
    public double getRenderPosY()
    {
        return RenderAdapter.renderPosY();
    }

    @Override
    public double getRenderPosZ()
    {
        return RenderAdapter.renderPosZ();
    }

    @Inject(
        method = "getAndUpdateRenderState",
        at = @At("RETURN"),
        locals = LocalCapture.CAPTURE_FAILSOFT)
    private void cacheEntityState(Entity entity,
                                  float tickDelta,
                                  CallbackInfoReturnable<EntityRenderState> cir,
                                  EntityRenderer renderer)
    {
        EntityRenderState state = cir.getReturnValue();
        RenderManagerHooks.cache(state, entity);
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/render/state/CameraRenderState;DDDLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;)V",
        at = @At("HEAD"),
        cancellable = true)
    private void preRenderEntityHook(EntityRenderState state,
                                     CameraRenderState cameraState,
                                     double x, double y, double z,
                                     MatrixStack matrices,
                                     OrderedRenderCommandQueue queue,
                                     CallbackInfo ci)
    {
        Entity entity = RenderManagerHooks.entityFor(state);
        if (entity == null)
        {
            return;
        }

        EntityRenderer<?, ?> renderer = rendererFor(state);
        float partialTicks = RenderAdapter.partialTicks();
        RenderEntityEvent pre = new RenderEntityEvent.Pre(
            renderer, entity, x, y, z,
            entity.getYaw(partialTicks), partialTicks);
        Bus.EVENT_BUS.post(pre);
        if (pre.isCancelled())
        {
            Bus.EVENT_BUS.post(new RenderEntityEvent.Post(renderer, entity));
            RenderManagerHooks.forget(state);
            ci.cancel();
        }
    }

    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/client/render/state/CameraRenderState;DDDLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;)V",
        at = @At("TAIL"))
    private void postRenderEntityHook(EntityRenderState state,
                                      CameraRenderState cameraState,
                                      double x, double y, double z,
                                      MatrixStack matrices,
                                      OrderedRenderCommandQueue queue,
                                      CallbackInfo ci)
    {
        Entity entity = RenderManagerHooks.entityFor(state);
        if (entity != null)
        {
            Bus.EVENT_BUS.post(new RenderEntityEvent.Post(
                rendererFor(state), entity));
        }
        RenderManagerHooks.forget(state);
    }

    @SuppressWarnings("unchecked")
    private <S extends EntityRenderState> EntityRenderer<?, ?> rendererFor(S state)
    {
        return (EntityRenderer<?, ?>) (EntityRenderer<?, ? super S>)
            ((EntityRenderManager) (Object) this).getRenderer(state);
    }
}
