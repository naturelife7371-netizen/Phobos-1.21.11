package me.earth.earthhack.impl.modules.render.chams;

import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.chams.mode.ChamsMode;
import me.earth.earthhack.impl.modules.render.chams.mode.WireFrameMode;
import me.earth.earthhack.impl.modules.render.esp.ESP;
import me.earth.earthhack.impl.util.render.GlShader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec2f;
import org.joml.Vector4f;

import java.awt.*;

final class ListenerModelPre extends ModuleListener<Chams, ModelRenderEvent.Pre> {

    public ListenerModelPre(Chams module) {
        super(module, ModelRenderEvent.Pre.class);
    }

    @Override
    public void invoke(ModelRenderEvent.Pre event) {
        if (!ESP.isRendering
                && (module.wireframe.getValue() == WireFrameMode.Pre
                    || module.wireframe.getValue() == WireFrameMode.All)) {
            module.doWireFrame(event);
        }

        if (ESP.isRendering) {
            return;
        }

        ChamsMode mode = module.mode.getValue();
        if (mode == ChamsMode.CSGO) {
            if (module.isValid(event.getEntity())) {
                event.setCancelled(true);
                if (module.xqz.getValue()) {
                    render(event, new Color(255, 0, 0, 255), true, true);
                }
                render(event, new Color(0, 255, 0, 255), true, false);
            }
        } else if (mode == ChamsMode.Better
                && event.getEntity() instanceof PlayerEntity) {
            event.setCancelled(true);
            render(event, module.getWallsColor(event.getEntity()), true, true);
            if (module.xqz.getValue()) {
                render(event, module.getVisibleColor(event.getEntity()), false, false);
            }
        } else if (mode == ChamsMode.JelloBottom
                && module.isValid(event.getEntity())) {
            event.setCancelled(true);
            render(event, module.getVisibleColor(event.getEntity()), false, false);
            render(event,
                  module.xqz.getValue()
                      ? module.getWallsColor(event.getEntity())
                      : module.getVisibleColor(event.getEntity()),
                  true, true);
        }

        GlShader shader = shaderFor(mode);
        if (shader != null && module.isValid(event.getEntity())) {
            event.setCancelled(true);
            applyShader(shader, event);
            if (module.xqz.getValue()) {
                render(event, module.getWallsColor(event.getEntity()), true, true);
            }
            render(event, module.getVisibleColor(event.getEntity()), true, false);
            shader.unbind();
        }

        if (mode == ChamsMode.Image
                && module.isValid(event.getEntity())
                && module.imageShader != null) {
            event.setCancelled(true);
            GlShader imageShader = module.imageShader;
            boolean shadows = mc.options.getEntityShadows().getValue();
            try {
                imageShader.bind();
                imageShader.set("sampler", 0);
                imageShader.set("overlaySampler", 0);
                imageShader.set("mixFactor", module.mixFactor.getValue());
                imageShader.set("alpha", module.getAlpha());
                imageShader.set("imageX", 0.0F);
                imageShader.set("imageY", 0.0F);
                imageShader.set("imageWidth", (float) mc.getWindow().getFramebufferWidth());
                imageShader.set("imageHeight", (float) mc.getWindow().getFramebufferHeight());
                imageShader.set("imageDimensions", new Vector4f(
                        0.0F, 0.0F,
                        mc.getWindow().getFramebufferWidth(),
                        mc.getWindow().getFramebufferHeight()));
                mc.options.getEntityShadows().setValue(false);
                module.renderLayers = false;
                if (module.xqz.getValue()) {
                    render(event, module.getWallsColor(event.getEntity()), true, true);
                }
                render(event, module.getVisibleColor(event.getEntity()), true, false);
            } finally {
                module.renderLayers = true;
                mc.options.getEntityShadows().setValue(shadows);
                imageShader.unbind();
            }
        }
    }

    private GlShader shaderFor(ChamsMode mode) {
        switch (mode) {
            case FireShader:
                return module.fireShader;
            case GalaxyShader:
                return module.galaxyShader;
            case WaterShader:
                return module.waterShader;
            case CustomShader:
                return module.customShader;
            default:
                return null;
        }
    }

    private void applyShader(GlShader shader, ModelRenderEvent.Pre event) {
        shader.bind();
        shader.set("time",
                (System.currentTimeMillis() - module.initTime) / 2000.0F);
        shader.set("resolution", new Vec2f(
                mc.getWindow().getFramebufferWidth() * 2.0F,
                mc.getWindow().getFramebufferHeight() * 2.0F));
        shader.set("tex", 0);
        shader.set("sampler", 0);
        shader.set("alpha", module.getAlpha());
    }

    private void render(ModelRenderEvent.Pre event, Color color,
                        boolean translucent) {
        render(event, color, translucent, false);
    }

    private void render(ModelRenderEvent.Pre event, Color color,
                        boolean translucent, boolean throughWalls) {
        ModelRenderBridge.render(event.getModel(), color.getRGB(),
                module.texture.getValue(), translucent, throughWalls);
    }
}
