package me.earth.earthhack.impl.modules.render.trails;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.breadcrumbs.util.Trace;
import me.earth.earthhack.impl.util.animation.TimeAnimation;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.util.List;
import java.util.Map;

final class ListenerRender extends ModuleListener<Trails, Render3DEvent>
{
    public ListenerRender(Trails module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        for (Map.Entry<Integer, List<Trace>> entry : module.traceLists.entrySet())
        {
            RenderUtil.startRender();
            RenderAdapter.lineWidth(module.width.getValue());
            VertexConsumer consumer = RenderAdapter.lines(
                    module.width.getValue(), true);
            MatrixStack.Entry matrix = RenderAdapter.matrixEntry();

            TimeAnimation animation = module.ids.get(entry.getKey());
            if (animation != null)
            {
                animation.add(event.getPartialTicks());
            }
            int color = alphaColor(animation);

            for (Trace trace : entry.getValue())
            {
                renderTrace(consumer, matrix, trace.getTrace(), color);
            }

            Trace trace = module.traces.get(entry.getKey());
            if (trace != null)
            {
                renderTrace(consumer, matrix, trace.getTrace(), color);
            }

            RenderUtil.endRender();
        }
    }

    private void renderTrace(VertexConsumer consumer, MatrixStack.Entry entry,
                             List<Trace.TracePos> trace, int color)
    {
        Trace.TracePos previous = null;
        for (Trace.TracePos current : trace)
        {
            if (previous != null)
            {
                line(consumer, entry, previous, current, color);
            }
            previous = current;
        }
    }

    private void line(VertexConsumer consumer, MatrixStack.Entry entry,
                      Trace.TracePos from, Trace.TracePos to, int color)
    {
        RenderAdapter.line(consumer, entry,
                from.getPos().x - Interpolation.getRenderPosX(),
                from.getPos().y - Interpolation.getRenderPosY(),
                from.getPos().z - Interpolation.getRenderPosZ(),
                to.getPos().x - Interpolation.getRenderPosX(),
                to.getPos().y - Interpolation.getRenderPosY(),
                to.getPos().z - Interpolation.getRenderPosZ(),
                color, module.width.getValue());
    }

    private int alphaColor(TimeAnimation animation)
    {
        Color color = module.color.getValue();
        double current = animation == null ? 0.0D : animation.getCurrent();
        int alpha = Math.round(MathHelper.clamp(
                (float) (color.getAlpha() - current / 255.0D), 0.0F,
                255.0F));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                alpha).getRGB();
    }
}
