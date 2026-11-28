package me.earth.earthhack.impl.modules.render.breadcrumbs;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.breadcrumbs.util.Trace;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;
import java.util.List;

final class ListenerRender extends ModuleListener<BreadCrumbs, Render3DEvent>
{
    public ListenerRender(BreadCrumbs module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (!module.render.getValue() || module.trace == null)
        {
            return;
        }

        RenderUtil.startRender();
        RenderAdapter.lineWidth(module.width.getValue());
        VertexConsumer consumer = RenderAdapter.lines(
                module.width.getValue(), true);
        MatrixStack.Entry entry = RenderAdapter.matrixEntry();

        for (Trace trace : module.positions)
        {
            renderTrace(consumer, entry, trace.getTrace());
        }
        renderTrace(consumer, entry, module.trace.getTrace());

        RenderUtil.endRender();
    }

    private void renderTrace(VertexConsumer consumer,
                             MatrixStack.Entry entry,
                             List<Trace.TracePos> trace)
    {
        Trace.TracePos previous = null;
        for (Trace.TracePos current : trace)
        {
            if (previous != null)
            {
                line(consumer, entry, previous, current);
            }
            previous = current;
        }

        if (module.fade.getValue())
        {
            trace.removeIf(Trace.TracePos::shouldRemoveTrace);
        }
    }

    private void line(VertexConsumer consumer, MatrixStack.Entry entry,
                      Trace.TracePos from, Trace.TracePos to)
    {
        int color = colorFor(to);
        RenderAdapter.line(consumer, entry,
                from.getPos().x - Interpolation.getRenderPosX(),
                from.getPos().y - Interpolation.getRenderPosY(),
                from.getPos().z - Interpolation.getRenderPosZ(),
                to.getPos().x - Interpolation.getRenderPosX(),
                to.getPos().y - Interpolation.getRenderPosY(),
                to.getPos().z - Interpolation.getRenderPosZ(),
                color, module.width.getValue());
    }

    private int colorFor(Trace.TracePos tracePos)
    {
        Color color = module.color.getValue();
        float percentage;
        if (module.fade.getValue())
        {
            percentage = MathHelper.clamp(
                    (color.getAlpha() / (float) module.fadeDelay.getValue())
                            * (tracePos.getTime() - System.currentTimeMillis()),
                    0.0F, color.getBlue()) / color.getBlue();
        }
        else
        {
            percentage = color.getAlpha();
        }
        int alpha = Math.round(MathHelper.clamp(percentage, 0.0F, 1.0F)
                * 255.0F);
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                alpha).getRGB();
    }
}
