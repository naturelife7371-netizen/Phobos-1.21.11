package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.util.interfaces.Globals;
import net.minecraft.entity.Entity;

/**
 * World-to-screen projection helper backed by the active render event.
 */
public class VectorUtil implements Globals
{
    public static Plane toScreen(double x, double y, double z)
    {
        Entity view = mc.getCameraEntity();
        if (view == null)
        {
            return new Plane(0.0D, 0.0D, false);
        }

        GLUProjection.Projection projection =
                GLUProjection.getInstance().project(
                        x - RenderAdapter.renderPosX(),
                        y - RenderAdapter.renderPosY(),
                        z - RenderAdapter.renderPosZ(),
                        GLUProjection.ClampMode.ORTHOGONAL, true);
        boolean visible = projection.isType(
                GLUProjection.Projection.Type.INSIDE);
        return new Plane(projection.getX(), projection.getY(), visible);
    }

    public static class Plane
    {
        private final double x;
        private final double y;
        private final boolean visible;

        public Plane(double x, double y, boolean visible)
        {
            this.x = x;
            this.y = y;
            this.visible = visible;
        }

        public double getX()
        {
            return x;
        }

        public double getY()
        {
            return y;
        }

        public boolean isVisible()
        {
            return visible;
        }
    }
}
