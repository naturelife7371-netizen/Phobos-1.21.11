package me.earth.earthhack.impl.modules.render.esp;

import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.esp.mode.EspMode;

import java.awt.Color;

final class ListenerModel extends ModuleListener<ESP, ModelRenderEvent.Pre>
{
    public ListenerModel(ESP module)
    {
        super(module, ModelRenderEvent.Pre.class);
    }

    @Override
    public void invoke(ModelRenderEvent.Pre event)
    {
        if (module.mode.getValue() != EspMode.Outline
                || !module.isValid(event.getEntity()))
        {
            return;
        }

        event.setCancelled(true);
        float width = module.lineWidth.getValue();
        Color color = module.getEntityColor(event.getEntity());

        try {
            module.renderOne(width);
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
