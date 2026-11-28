package me.earth.earthhack.impl.modules.render.search;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;

final class ListenerRender extends ModuleListener<Search, Render3DEvent>
{
    public ListenerRender(Search module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    @SuppressWarnings("CommentedOutCode")
    public void invoke(Render3DEvent event)
    {
        int count = 0;
        module.found = 0;
        boolean inRange = module.countInRange.getValue();
        boolean colored = module.coloredTracers.getValue();
        double distance = MathUtil.square(module.range.getValue());

        Entity renderEntity = RenderUtil.getEntity();
        if (renderEntity == null)
        {
            return;
        }

        Frustum frustum = Interpolation.createFrustum(renderEntity);

        for (SearchResult result : module.toRender.values())
        {
            if (!inRange)
            {
                module.found++;
            }

            BlockPos pos = result.getPos();
            if (renderEntity.getEntityPos().squaredDistanceTo(
                    pos.getX(), pos.getY(), pos.getZ()) <= distance)
            {
                if (inRange)
                {
                    module.found++;
                }

                if (++count > module.maxBlocks.getValue())
                {
                    continue;
                }

                Color color = result.getColor();

                if (module.lines.getValue() || module.fill.getValue())
                {
                    Box bb = result.getBb();

                    if (frustum.isVisible(bb))
                    {
                        Box box = Interpolation.offsetRenderPos(bb);

                        if (module.lines.getValue())
                        {
                            RenderUtil.startRender();
                            RenderUtil.drawOutline(box, 1.5f, color);
                            RenderUtil.endRender();
                        }

                        if (module.fill.getValue())
                        {
                            RenderUtil.startRender();
                            RenderUtil.drawBox(box, color);
                            RenderUtil.endRender();
                        }
                    }
                }

                if (module.tracers.getValue())
                {
                    renderTracer(renderEntity, pos,
                            colored ? color : Color.WHITE);
                }
            }
        }
    }

    private void renderTracer(Entity renderEntity, BlockPos pos, Color color)
    {
        RenderUtil.startRender();
        RenderAdapter.lineWidth(1.5f);
        VertexConsumer consumer = RenderAdapter.lines(1.5f, true);
        MatrixStack.Entry entry = RenderAdapter.matrixEntry();

        Vec3d eye = Interpolation.interpolateEntity(renderEntity);
        Vec3d look = new Vec3d(0.0, 0.0, 1.0)
                .rotateX(-(float) Math.toRadians(renderEntity.getPitch()))
                .rotateY(-(float) Math.toRadians(renderEntity.getYaw()));

        RenderAdapter.line(consumer, entry,
                eye.x + look.x,
                eye.y + renderEntity.getEyeHeight(renderEntity.getPose())
                        + look.y,
                eye.z + look.z,
                pos.getX() + 0.5 - Interpolation.getRenderPosX(),
                pos.getY() + 0.5 - Interpolation.getRenderPosY(),
                pos.getZ() + 0.5 - Interpolation.getRenderPosZ(),
                color.getRGB(), 1.5f);

        RenderAdapter.lineWidth(1.0f);
        RenderUtil.endRender();
    }
}
