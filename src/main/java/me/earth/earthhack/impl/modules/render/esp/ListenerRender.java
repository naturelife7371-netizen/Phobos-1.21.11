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
        if (mc.world == null || mc.player == null)
        {
            if (module.phase.getValue())
            {
                module.phasing.clear();
            }
            return;
        }

        // One frustum per frame for every ESP part. Building it per entity and
        // repeatedly rewriting client options were the main frame-time spikes.
        Entity renderEntity = RenderUtil.getEntity();
        Frustum frustum = renderEntity == null
                ? null : Interpolation.createFrustum(renderEntity);

        if (module.phase.getValue()) {
            for (PlayerEntity player : module.phasing) {
                if (player == null || player.isRemoved()) {
                    continue;
                }

                double wx = Interpolation.interpolateLastTickPos(
                        player.getX(), player.lastX);
                double wy = Interpolation.interpolateLastTickPos(
                        player.getY(), player.lastY);
                double wz = Interpolation.interpolateLastTickPos(
                        player.getZ(), player.lastZ);
                double x = wx - Interpolation.getRenderPosX();
                double y = wy - Interpolation.getRenderPosY();
                double z = wz - Interpolation.getRenderPosZ();

                bb.setBB(x - 0.1, y, z - 0.1, x + 0.1, y, z + 0.1);
                // Frustum culling is world-space; MutableBB stores the
                // camera-relative coordinates used for drawing.
                if (frustum != null && !frustum.isVisible(new Box(
                        wx - 0.1, wy, wz - 0.1,
                        wx + 0.1, wy, wz + 0.1))) {
                    continue;
                }

                BBRender.renderBox(bb, Color.RED, Color.RED, 1.5f);
            }
        }

        EspMode mode = module.mode.getValue();
        if ((mode == EspMode.Outline || mode == EspMode.Box)
            && module.storage.getValue()) {
            module.drawTileEntities(frustum);
        }

        if (mode == EspMode.Box && frustum != null) {
            for (Entity entity : mc.world.getEntities()) {
                if (entity == null || entity.isRemoved()
                        || entity.equals(renderEntity)
                        || !module.isValid(entity)) {
                    continue;
                }

                Box entityBox = entity.getBoundingBox();
                if (!frustum.isVisible(entityBox)) {
                    continue;
                }

                // interpolateEntity returns camera relative coordinates while
                // the bounding box is in world space. Shift by the render
                // position, then apply the interpolation delta.
                Vec3d interp = Interpolation.interpolateEntity(entity);
                Box renderBox = Interpolation.interpolateAxis(entityBox)
                        .offset(interp.x - (entity.getX()
                                    - Interpolation.getRenderPosX()),
                                interp.y - (entity.getY()
                                    - Interpolation.getRenderPosY()),
                                interp.z - (entity.getZ()
                                    - Interpolation.getRenderPosZ()));

                Color c = module.getEntityColor(entity);
                RenderUtil.renderBox(renderBox,
                        new Color(c.getRed(), c.getGreen(), c.getBlue(), 60),
                        c, module.lineWidth.getValue());
            }
        }

        if (module.items.getValue()) {
            if (frustum == null) {
                return;
            }

            final GraphicsMode graphics = mc.options.getPreset().getValue();
            final double gammaSetting = mc.options.getGamma().getValue();
            final boolean changeGraphics = graphics != GraphicsMode.FAST;
            final boolean changeGamma = gammaSetting != 1.0D;
            try {
                if (changeGraphics) {
                    mc.options.getPreset().setValue(GraphicsMode.FAST);
                }
                ESP.isRendering = true;
                // 1.21.11 options clamp gamma to 0..1; the original 1.8 value
                // 100.0 is rejected by the option parser on every render tick.
                if (changeGamma) {
                    mc.options.getGamma().setValue(1.0D);
                }
                for (Entity entity : mc.world.getEntities()) {
                    if (!(entity instanceof ItemEntity) || entity.isRemoved()) {
                        continue;
                    }

                    Box itemBox = entity.getBoundingBox();
                    if (!frustum.isVisible(itemBox)) {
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
                if (changeGamma) {
                    mc.options.getGamma().setValue(gammaSetting);
                }
                if (changeGraphics) {
                    mc.options.getPreset().setValue(graphics);
                }
            }
        }
    }
}
