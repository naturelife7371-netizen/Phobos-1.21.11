package me.earth.earthhack.impl.modules.render.esp;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.esp.mode.EspMode;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import me.earth.earthhack.impl.util.render.mutables.BBRender;
import me.earth.earthhack.impl.util.render.mutables.MutableBB;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.awt.*;

final class ListenerRender extends ModuleListener<ESP, Render3DEvent>
{
    private final MutableBB bb = new MutableBB();

    public ListenerRender(ESP module)
    {
        super(module, Render3DEvent.class, Integer.MIN_VALUE);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (module.phase.getValue()) {
            if (mc.world == null || mc.player == null) {
                module.phasing.clear();
            } else {
                for (PlayerEntity player : module.phasing) {
                    if (player == null || player.isRemoved()) {
                        continue;
                    }
                    // TODO: make the esp look nicer
                    bb.setBB(
                        Interpolation.interpolateLastTickPos(
                            player.getX(), player.lastX)
                            - 0.1
                            - Interpolation.getRenderPosX(),
                        Interpolation.interpolateLastTickPos(
                            player.getY(), player.lastY)
                            - Interpolation.getRenderPosY(),
                        Interpolation.interpolateLastTickPos(
                            player.getZ(), player.lastZ)
                            - 0.1
                            - Interpolation.getRenderPosZ(),
                        Interpolation.interpolateLastTickPos(
                            player.getX(), player.lastX)
                            + 0.1
                            - Interpolation.getRenderPosX(),
                        Interpolation.interpolateLastTickPos(
                            player.getY(), player.lastY)
                            - Interpolation.getRenderPosY(),
                        Interpolation.interpolateLastTickPos(
                            player.getZ(), player.lastZ)
                            + 0.1
                            - Interpolation.getRenderPosZ()
                    );

                    BBRender.renderBox(bb, Color.RED, Color.RED, 1.5f);
                }
            }
        }

        if (module.mode.getValue() == EspMode.Outline
            && module.storage.getValue()) {
            module.drawTileEntities();
        }

        if (module.items.getValue()) {
            if (mc.world == null || mc.player == null) {
                return;
            }
            final GraphicsMode graphics = mc.options.getPreset().getValue();
            final double gammaSetting = mc.options.getGamma().getValue();
            try {
                mc.options.getPreset().setValue(GraphicsMode.FAST);
                ESP.isRendering = true;
                // 1.21.11 options clamp gamma to 0..1; the original 1.8 value
                // 100.0 is rejected by the option parser on every render tick.
                mc.options.getGamma().setValue(1.0D);
                Entity renderEntity = RenderUtil.getEntity();
                Frustum frustum = Interpolation.createFrustum(renderEntity);
                for (Entity entity : mc.world.getEntities()) {
                    if (!(entity instanceof ItemEntity) || entity.isRemoved()) {
                        continue;
                    }

                    Box bb = entity.getBoundingBox();
                    if (!frustum.isVisible(bb)) {
                        continue;
                    }
                    Vec3d i = Interpolation.interpolateEntity(entity);
                    RenderUtil.drawNametag(
                            ((ItemEntity) entity).getStack().getName().getString(),
                            i.x, i.y, i.z,
                            module.scale.getValue(),
                            0xffffffff,
                            false);
                    RenderUtil.color(1.0f, 1.0f, 1.0f, 1.0f);
                }
            } finally {
                ESP.isRendering = false;
                mc.options.getGamma().setValue(gammaSetting);
                mc.options.getPreset().setValue(graphics);
            }
        }
    }
}
