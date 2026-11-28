package me.earth.earthhack.impl.modules.render.tracers;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.core.ducks.entity.IEntityRenderer;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.render.esp.ESP;
import me.earth.earthhack.impl.modules.render.tracers.mode.BodyPart;
import me.earth.earthhack.impl.modules.render.tracers.mode.TracerMode;
import me.earth.earthhack.impl.util.render.ColorHelper;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;

import java.awt.*;

final class ListenerRender extends ModuleListener<Tracers, Render3DEvent>
{
    private static final ModuleCache<ESP> ESP = Caches.getModule(ESP.class);

    public ListenerRender(Tracers module)
    {
        super(module, Render3DEvent.class, Integer.MIN_VALUE);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (mc.world == null || mc.player == null)
        {
            return;
        }

        Entity renderEntity = mc.getCameraEntity() == null ? mc.player : mc.getCameraEntity();
        if (renderEntity == null)
        {
            return;
        }

        int i = 0;
        for (Entity entity : module.sorted)
        {
            if (i >= module.tracers.getValue())
            {
                break;
            }

            if (module.isValid(entity))
            {
                Vec3d interpolation = Interpolation.interpolateEntity(entity);
                double x = interpolation.x;
                double y = interpolation.y;
                double z = interpolation.z;

                Box bb;
                if (module.target.getValue() == BodyPart.Head)
                {
                    bb = new Box(x - 0.25, y + entity.getHeight() - 0.45, z - 0.25, x + 0.25, y + entity.getHeight() + 0.055, z + 0.25);
                }
                else
                {
                    bb = new Box(x - 0.4, y, z - 0.4, x + 0.4, y + entity.getHeight() + 0.18, z + 0.4);
                }

                RenderUtil.startRender();

                Color color;
                if (entity instanceof PlayerEntity && Managers.FRIENDS.contains(entity.getName().getString()))
                {
                    color = new Color(0.33333334f, 0.78431374f, 0.78431374f, 0.55f);
                }
                else
                {
                    float distance = (float) renderEntity.distanceTo(entity);

                    float red;
                    if (distance >= 60.0f)
                    {
                        red = 120.0f;
                    }
                    else
                    {
                        red = distance + distance;
                    }

                    color = ColorHelper.toColor(red, 100.0f, 50.0f, 0.55f);
                }
                RenderUtil.color(color.getRed() / 255.0f,
                        color.getGreen() / 255.0f,
                        color.getBlue() / 255.0f,
                        color.getAlpha() / 255.0f);
                RenderUtil.color(color);

                final boolean viewBobbing = mc.options.getBobView().getValue();
                mc.options.getBobView().setValue(false);
                ((IEntityRenderer) mc.gameRenderer).invokeOrientCamera(event.getPartialTicks());
                mc.options.getBobView().setValue(viewBobbing);
                float width = module.lineWidth.getValue();
                VertexConsumer consumer = RenderAdapter.lines(width, true);
                MatrixStack.Entry entry = event.matrices().peek();
                Vec3d eye = Interpolation.interpolateEntity(renderEntity);
                double eyeY = eye.y + renderEntity.getEyeHeight(renderEntity.getPose());
                Vec3d rotateYaw = new Vec3d(0.0, 0.0, 1.0)
                        .rotateX(-(float) Math.toRadians(renderEntity.getPitch()))
                        .rotateY(-(float) Math.toRadians(renderEntity.getYaw()));
                int argb = color.getRGB();

                if (module.mode.getValue() == TracerMode.Stem && !ESP.isEnabled())
                {
                    RenderAdapter.line(consumer, entry,
                            x, y, z, x, eyeY, z, argb, width);
                }

                if (module.lines.getValue())
                {
                    double targetY;
                    switch (module.target.getValue())
                    {
                        case Head:
                            targetY = y + entity.getHeight() - 0.18;
                            break;
                        case Body:
                            targetY = y + entity.getHeight() / 2.0f;
                            break;
                        default:
                            targetY = y;
                            break;
                    }
                    RenderAdapter.line(consumer, entry,
                            eye.x + rotateYaw.x, eyeY + rotateYaw.y,
                            eye.z + rotateYaw.z,
                            x, targetY, z, argb, width);
                }

                switch (module.mode.getValue())
                {
                    case Outline:
                    {
                        RenderUtil.doPosition(bb);
                        break;
                    }
                    case Fill:
                    {
                        RenderUtil.fillBox(bb);
                        break;
                    }
                }

                RenderUtil.endRender();
                i++;
            }
        }
    }

}
