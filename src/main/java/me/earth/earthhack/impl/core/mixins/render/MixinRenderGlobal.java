package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.util.RenderManagerHooks;
import me.earth.earthhack.impl.event.events.render.RenderEntityInWorldEvent;
import me.earth.earthhack.impl.event.events.render.RenderSkyEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.WorldBorderRendering;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.state.WorldBorderRenderState;
import net.minecraft.client.util.math.MatrixStack;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * World/sky bridge for the remaining render events. WorldRenderer's terrain
 * setup and entity counter were removed; XRay opacity and NoRender entities
 * are handled by their own bridges. Only RenderEntityInWorldEvent.Pre is
 * posted, matching the archive where Post was constructed but never posted.
 */
@Mixin(WorldRenderer.class)
public abstract class MixinRenderGlobal
{
    private static final String PUSH_ENTITIES =
        "pushEntityRenders(Lnet/minecraft/client/util/math/MatrixStack;" +
        "Lnet/minecraft/client/render/state/WorldRenderState;" +
        "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;)V";

    private static final String RENDER_BORDER =
        "method_62216(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;IF)V";

    private static final ModuleCache<NoRender> NO_RENDER =
            Caches.getModule(NoRender.class);

    @Redirect(
        method = PUSH_ENTITIES,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/EntityRenderManager;" +
                     "render(Lnet/minecraft/client/render/entity/state/" +
                     "EntityRenderState;" +
                     "Lnet/minecraft/client/render/state/CameraRenderState;" +
                     "DDDLnet/minecraft/client/util/math/MatrixStack;" +
                     "Lnet/minecraft/client/render/command/" +
                     "OrderedRenderCommandQueue;)V"))
    private void renderEntityHook(EntityRenderManager manager,
                                  EntityRenderState state,
                                  CameraRenderState cameraState,
                                  double x,
                                  double y,
                                  double z,
                                  MatrixStack matrices,
                                  OrderedRenderCommandQueue queue)
    {
        Entity entity = RenderManagerHooks.entityFor(state);
        RenderEntityInWorldEvent.Pre pre = new RenderEntityInWorldEvent.Pre(
                entity, RenderAdapter.partialTicks());
        Bus.EVENT_BUS.post(pre);
        if (!pre.isCancelled())
        {
            manager.render(state, cameraState, x, y, z, matrices, queue);
        }
    }

    @Redirect(
        method = RENDER_BORDER,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/WorldBorderRendering;" +
                     "render(Lnet/minecraft/client/render/state/" +
                     "WorldBorderRenderState;Lnet/minecraft/util/math/" +
                     "Vec3d;DD)V"))
    private void onRenderWorldBorder(WorldBorderRendering renderer,
                                     WorldBorderRenderState state,
                                     Vec3d cameraPos,
                                     double x,
                                     double z)
    {
        if (NO_RENDER.returnIfPresent(
                m -> m.isEnabled() && m.worldBorder.getValue(), false))
        {
            return;
        }
        renderer.render(state, cameraPos, x, z);
    }

    @Inject(
        method = "renderSky(Lnet/minecraft/client/render/FrameGraphBuilder;" +
                 "Lnet/minecraft/client/render/Camera;" +
                 "Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
        at = @At("TAIL"))
    private void renderSkyHook(FrameGraphBuilder frameGraph,
                               Camera camera,
                               GpuBufferSlice fog,
                               CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new RenderSkyEvent());
    }
}
