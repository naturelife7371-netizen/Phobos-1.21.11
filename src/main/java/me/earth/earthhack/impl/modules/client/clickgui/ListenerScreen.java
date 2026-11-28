package me.earth.earthhack.impl.modules.client.clickgui;

import me.earth.earthhack.client.gui.ClickGuiScreen;
import me.earth.earthhack.impl.event.events.render.GuiScreenEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;

final class ListenerScreen extends ModuleListener<ClickGui, GuiScreenEvent<?>>
{
    public ListenerScreen(ClickGui module)
    {
        super(module, GuiScreenEvent.class);
    }

    @Override
    public void invoke(GuiScreenEvent<?> event)
    {
        if (mc.currentScreen instanceof ClickGuiScreen)
        {
            module.fromEvent = true;
            module.disable();
        }
    }

}
