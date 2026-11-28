package me.earth.earthhack.impl.modules.render.logoutspots;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.logoutspots.util.LogoutSpot;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import me.earth.earthhack.impl.util.render.entity.StaticModelPlayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.joml.Quaternionf;

final class ListenerRender extends ModuleListener<LogoutSpots, Render3DEvent>
{
    public ListenerRender(LogoutSpots module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (module.render.getValue())
        {
            for (LogoutSpot spot : module.spots.values())
            {
                Box bb = Interpolation.interpolateAxis(spot.getBoundingBox());
                RenderUtil.startRender();

                if (module.chams.getValue()) {
                    StaticModelPlayer model = spot.getModel();
                    double x = spot.getX() - RenderAdapter.renderPosX();
                    double y = spot.getY() - RenderAdapter.renderPosY();
                    double z = spot.getZ() - RenderAdapter.renderPosZ();
                    MatrixStack matrices = event.matrices();
                    matrices.push();
                    matrices.translate(x, y, z);
                    matrices.multiply(new Quaternionf().setAngleAxis(
                            (float) Math.toRadians(180 - model.getYaw()),
                            0.0F, 1.0F, 0.0F));
                    matrices.scale(-1.0F, -1.0F, 1.0F);
                    double widthX = bb.maxX - bb.minX + 1;
                    double widthZ = bb.maxZ - bb.minZ + 1;
                    matrices.scale((float) widthX, (float) (bb.maxY - bb.minY), (float) widthZ);
                    matrices.translate(0.0F, -1.501F, 0.0F);

                    RenderUtil.color(module.fill.getValue());
                    model.render(0.0625f);
                    matrices.pop();
                }

                if (module.box.getValue()) {
                    RenderUtil.drawOutline(bb, 1.5f, module.outline.getValue());
                }

                RenderUtil.endRender();

                if (module.nametags.getValue()) {
                    String text = spot.getName()
                            + (module.time.getValue() ? " (" + MathUtil.round((System.currentTimeMillis() - spot.getTimeStamp()) / 1000.0, 1) + "s)" : "")
                            + " XYZ : "
                            + MathUtil.round(spot.getX(), 1)
                            + ", "
                            + MathUtil.round(spot.getY(), 1)
                            + ", "
                            + MathUtil.round(spot.getZ(), 1)
                            + " ("
                            + MathUtil.round(spot.getDistance(), 1)
                            + ")";

                    RenderUtil.drawNametag(text, bb, module.scale.getValue(), module.color.getValue().hashCode());
                }
            }
        }
    }

}
