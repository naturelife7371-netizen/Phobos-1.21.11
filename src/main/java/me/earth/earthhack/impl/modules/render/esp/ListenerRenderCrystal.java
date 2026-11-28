package me.earth.earthhack.impl.modules.render.esp;

import me.earth.earthhack.impl.event.events.render.CrystalRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.esp.mode.EspMode;
import me.earth.earthhack.impl.util.render.RenderUtil;

import java.awt.Color;

// TODO: YES, this is duplicate code, see ListenerRender
final class ListenerRenderCrystal
        extends ModuleListener<ESP, CrystalRenderEvent.Pre>
{
    public ListenerRenderCrystal(ESP module)
    {
        super(module, CrystalRenderEvent.Pre.class);
    }

    @Override
    public void invoke(CrystalRenderEvent.Pre event)
    {
        if (module.mode.getValue() != EspMode.Outline
                || !module.misc.getValue()
                || event.getEntity() == null
                || event.getEntity().isRemoved())
        {
            return;
        }

        if (RenderUtil.getEntity() == null
                || RenderUtil.getEntity().equals(event.getEntity()))
        {
            return;
        }

        event.setCancelled(true);
        float width = module.lineWidth.getValue();
        Color color = module.getEntityColor(event.getEntity());

        module.renderOne(width);
        try {
            ModelRenderBridge.wireframe(event.getModel(), color.getRGB(),
                    width, true);
            module.renderTwo();
            module.renderThree();
            module.renderFour(color);
            ModelRenderBridge.wireframe(event.getModel(), color.getRGB(),
                    width, false);
        } finally {
            module.renderFive();
        }
    }
}
