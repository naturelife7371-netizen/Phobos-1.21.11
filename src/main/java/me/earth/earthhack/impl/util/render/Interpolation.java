package me.earth.earthhack.impl.util.render;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityNoInterp;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.nointerp.NoInterp;
import me.earth.earthhack.impl.util.render.mutables.MutableBB;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Interpolation implements Globals
{
    private static final ModuleCache<NoInterp> NOINTERP =
            Caches.getModule(NoInterp.class);

    public static Vec3d interpolatedEyePos()
    {
        return mc.player == null ? Vec3d.ZERO : mc.player.getEyePos();
    }

    public static Vec3d interpolatedEyeVec()
    {
        return mc.player == null
                ? Vec3d.ZERO
                : mc.player.getRotationVec(partialTicks());
    }

    public static Vec3d interpolatedEyeVec(PlayerEntity player)
    {
        return player.getRotationVec(partialTicks());
    }

    public static Vec3d interpolateEntity(Entity entity)
    {
        double x;
        double y;
        double z;

        if (useNoInterp(entity))
        {
            IEntityNoInterp noInterp = (IEntityNoInterp) entity;
            x = interpolateLastTickPos(noInterp.getNoInterpX(), entity.lastX)
                    - getRenderPosX();
            y = interpolateLastTickPos(noInterp.getNoInterpY(), entity.lastY)
                    - getRenderPosY();
            z = interpolateLastTickPos(noInterp.getNoInterpZ(), entity.lastZ)
                    - getRenderPosZ();
        }
        else
        {
            x = interpolateLastTickPos(entity.getX(), entity.lastX)
                    - getRenderPosX();
            y = interpolateLastTickPos(entity.getY(), entity.lastY)
                    - getRenderPosY();
            z = interpolateLastTickPos(entity.getZ(), entity.lastZ)
                    - getRenderPosZ();
        }

        return new Vec3d(x, y, z);
    }

    public static Vec3d interpolateEntityNoRenderPos(Entity entity)
    {
        double x;
        double y;
        double z;

        if (useNoInterp(entity))
        {
            IEntityNoInterp noInterp = (IEntityNoInterp) entity;
            x = interpolateLastTickPos(noInterp.getNoInterpX(), entity.lastX);
            y = interpolateLastTickPos(noInterp.getNoInterpY(), entity.lastY);
            z = interpolateLastTickPos(noInterp.getNoInterpZ(), entity.lastZ);
        }
        else
        {
            x = interpolateLastTickPos(entity.getX(), entity.lastX);
            y = interpolateLastTickPos(entity.getY(), entity.lastY);
            z = interpolateLastTickPos(entity.getZ(), entity.lastZ);
        }

        return new Vec3d(x, y, z);
    }

    private static boolean useNoInterp(Entity entity)
    {
        return NOINTERP.isEnabled()
                && NOINTERP.get().isSilent()
                && entity instanceof IEntityNoInterp
                && ((IEntityNoInterp) entity).isNoInterping();
    }

    public static Vec3d interpolateVectors(Vec3d current, Vec3d last)
    {
        double x = interpolateLastTickPos(current.x, last.x) - getRenderPosX();
        double y = interpolateLastTickPos(current.y, last.y) - getRenderPosY();
        double z = interpolateLastTickPos(current.z, last.z) - getRenderPosZ();
        return new Vec3d(x, y, z);
    }

    public static double interpolateLastTickPos(double pos, double lastPos)
    {
        return lastPos + (pos - lastPos) * partialTicks();
    }

    private static float partialTicks()
    {
        return RenderAdapter.partialTicks();
    }

    public static Box interpolatePos(BlockPos pos, float height)
    {
        double x = pos.getX() - getRenderPosX();
        double y = pos.getY() - getRenderPosY();
        double z = pos.getZ() - getRenderPosZ();
        return new Box(x, y, z, x + 1.0, y + height, z + 1.0);
    }

    public static Box interpolateAxis(Box bb)
    {
        return new Box(
                bb.minX - getRenderPosX(),
                bb.minY - getRenderPosY(),
                bb.minZ - getRenderPosZ(),
                bb.maxX - getRenderPosX(),
                bb.maxY - getRenderPosY(),
                bb.maxZ - getRenderPosZ());
    }

    public static void interpolateMutable(MutableBB bb)
    {
        bb.minX -= getRenderPosX();
        bb.minY -= getRenderPosY();
        bb.minZ -= getRenderPosZ();
        bb.maxX -= getRenderPosX();
        bb.maxY -= getRenderPosY();
        bb.maxZ -= getRenderPosZ();
    }

    public static Box offsetRenderPos(Box bb)
    {
        return bb.offset(-getRenderPosX(), -getRenderPosY(), -getRenderPosZ());
    }

    public static double getRenderPosX()
    {
        return RenderAdapter.renderPosX();
    }

    public static double getRenderPosY()
    {
        return RenderAdapter.renderPosY();
    }

    public static double getRenderPosZ()
    {
        return RenderAdapter.renderPosZ();
    }

    public static Frustum createFrustum(Entity entity)
    {
        Frustum frustum = new Frustum(
                RenderAdapter.matrices().peek().getPositionMatrix(),
                mc.gameRenderer.getBasicProjectionMatrix(mc.options.getFov().getValue()));
        setFrustum(frustum, entity);
        return frustum;
    }

    public static void setFrustum(Frustum frustum, Entity entity)
    {
        // Vanilla builds the frustum around Camera.getCameraPos(). Using the
        // interpolated entity instead culls the lower/side parts of ESP in
        // third person and when the camera lags behind the player.
        frustum.setPosition(RenderAdapter.renderPosX(),
                            RenderAdapter.renderPosY(),
                            RenderAdapter.renderPosZ());
    }
}
