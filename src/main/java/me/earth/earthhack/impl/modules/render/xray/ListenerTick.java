package me.earth.earthhack.impl.modules.render.xray;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;

final class ListenerTick extends ModuleListener<XRay, TickEvent>
{
    private int lastOpacity = 0;

    public ListenerTick(XRay module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (module.getMode() == XrayMode.Opacity)
        {
            if (lastOpacity != module.getOpacity())
            {
                module.loadRenderers();
                lastOpacity = module.getOpacity();
            }

            // 1.21.11 options clamp gamma to 0..1; the original 1.8 value
            // 11.0 is rejected by the option parser on every render tick.
            mc.options.getGamma().setValue(1.0D);
        }
    }

}
