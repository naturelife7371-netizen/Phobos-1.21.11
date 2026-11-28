package me.earth.earthhack.impl.modules.render.skybox;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import me.earth.earthhack.impl.event.events.render.RenderSkyboxEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec2f;
import org.joml.Vector4f;

import java.awt.Color;

final class ListenerRenderSkybox
        extends ModuleListener<Skybox, RenderSkyboxEvent>
{
    ListenerRenderSkybox(Skybox module)
    {
        super(module, RenderSkyboxEvent.class, 10000);
    }

    @Override
    public void invoke(RenderSkyboxEvent event)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null
                || mc.player == null
                || mc.getFramebuffer() == null)
        {
            return;
        }

        Camera camera = event.camera();
        if (camera == null || !camera.isReady())
        {
            return;
        }

        GpuTextureView target = RenderSystem.outputColorTextureOverride != null
                ? RenderSystem.outputColorTextureOverride
                : mc.getFramebuffer().getColorAttachmentView();
        if (target == null)
        {
            return;
        }

        int width = mc.getWindow().getScaledWidth();
        int height = mc.getWindow().getScaledHeight();
        Color color = module.color.getValue();

        module.shader.bind();
        module.shader.set("resolution", new Vec2f(width, height));
        module.shader.set("time",
                (System.nanoTime() - module.startTime) / 1_000_000_000.0f);
        module.shader.set("speed", module.speed.getValue());
        module.shader.set("yaw", camera.getYaw());
        module.shader.set("pitch", camera.getPitch());
        module.shader.set("alpha", module.alpha.getValue());
        module.shader.set("mode", module.mode.getValue().ordinal());
        module.shader.set("color", new Vector4f(
                color.getRed() / 255.0f,
                color.getGreen() / 255.0f,
                color.getBlue() / 255.0f,
                color.getAlpha() / 255.0f));
        module.shader.modernShader().draw(target, width, height);
        module.shader.unbind();
    }
}
