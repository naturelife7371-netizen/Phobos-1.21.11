package me.earth.earthhack.impl.modules.player.speedmine;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.player.speedmine.mode.ESPMode;
import me.earth.earthhack.impl.util.minecraft.PlayerUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import net.minecraft.util.math.Box;

final class ListenerRender extends ModuleListener<Speedmine, Render3DEvent>
{
    public ListenerRender(Speedmine module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (!PlayerUtil.isCreative(mc.player)
                && module.esp.getValue() != ESPMode.None
                && module.bb != null)
        {
            
            

            float max = Math.min(module.maxDamage, 1.0f);
            Box renderBB = module.bb;
            if (module.growRender.getValue() && max < 1.0f)
            {
                renderBB = renderBB.expand(-0.5 + (max / 2.0));
            }

            Box bb = Interpolation.interpolateAxis(renderBB);
            module.esp.getValue().drawEsp(module, bb, max);

            
            
            
        }
    }

}
