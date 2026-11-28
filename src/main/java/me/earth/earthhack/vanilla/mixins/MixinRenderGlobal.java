package me.earth.earthhack.vanilla.mixins;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.PostRenderEntitiesEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.util.Handle;
import net.minecraft.util.profiler.Profiler;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class MixinRenderGlobal
{
    /**
     * renderMain now only builds the frame graph. The main pass renderer is
     * method_62214, which still issues RenderDispatcher.render() after the
     * entity commands have been submitted.
     */
    @Inject(
        method = "method_62214(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;" +
                 "Lnet/minecraft/client/render/state/WorldRenderState;" +
                 "Lnet/minecraft/util/profiler/Profiler;" +
                 "Lorg/joml/Matrix4f;" +
                 "Lnet/minecraft/client/util/Handle;" +
                 "Lnet/minecraft/client/util/Handle;Z" +
                 "Lnet/minecraft/client/util/Handle;" +
                 "Lnet/minecraft/client/util/Handle;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/command/RenderDispatcher;render()V",
            shift = At.Shift.AFTER))
    private void renderEntitiesHook(GpuBufferSlice fog,
                                    WorldRenderState state,
                                    Profiler profiler,
                                    Matrix4f projectionMatrix,
                                    Handle firstHandle,
                                    Handle secondHandle,
                                    boolean blockOutlines,
                                    Handle thirdHandle,
                                    Handle fourthHandle,
                                    CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new PostRenderEntitiesEvent(
                MinecraftClient.getInstance()
                        .getRenderTickCounter()
                        .getTickProgress(false),
                0));
    }

}
