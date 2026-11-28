package me.earth.earthhack.impl.modules.player.automine;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.player.speedmine.Speedmine;
import me.earth.earthhack.impl.modules.player.speedmine.mode.ESPMode;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.awt.Color;

/**
 * Draws the same breaking-state ESP Speedmine shows, for the block AutoMine
 * is currently attacking through Speedmine.
 */
final class ListenerRender extends ModuleListener<AutoMine, Render3DEvent>
{
    ListenerRender(AutoMine module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (module.esp.getValue() == ESPMode.None
                || mc.player == null
                || mc.world == null)
        {
            return;
        }

        Speedmine speedmine = AutoMine.SPEED_MINE.get();
        if (speedmine == null
                || !speedmine.isEnabled()
                || speedmine.getPos() == null)
        {
            return;
        }

        BlockPos pos = speedmine.getPos();
        if (module.current != null && !module.current.equals(pos))
        {
            return;
        }

        float max = Math.min(Math.max(speedmine.maxDamage, 0.0f), 1.0f);
        Box renderBB = new Box(pos).expand(0.0020000000949949026);
        if (module.growRender.getValue() && max < 1.0f)
        {
            renderBB = renderBB.expand(-0.5 + (max / 2.0));
        }

        Box bb = Interpolation.interpolateAxis(renderBB);
        int red = (int) (255 - 255 * max);
        int green = (int) (255 * max);
        Color outline = new Color(red, green, 0,
                                  module.outlineAlpha.getValue());
        Color block = new Color(red, green, 0,
                                module.blockAlpha.getValue());

        RenderUtil.startRender();
        if (module.esp.getValue() == ESPMode.Outline
                || module.esp.getValue() == ESPMode.Box)
        {
            RenderUtil.drawOutline(bb, 1.5F, outline);
        }
        if (module.esp.getValue() == ESPMode.Block
                || module.esp.getValue() == ESPMode.Box)
        {
            RenderUtil.drawBox(bb, block);
        }
        RenderUtil.endRender();
    }
}
