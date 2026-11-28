package me.earth.earthhack.impl.modules.client.clickgui;

import me.earth.earthhack.client.gui.ClickGuiScreen;
import me.earth.earthhack.client.gui.SettingScreen;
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
        // setScreen posts this event at HEAD, so currentScreen is still the
        // screen being replaced. A ClickGuiScreen -> SettingScreen transition
        // is navigation inside the same gui, not the user closing ClickGui.
        // Disabling here used to restore the saved parent screen and destroy
        // the settings editor (including its BIND/value inputs) immediately.
        if (mc.currentScreen instanceof ClickGuiScreen
                && !(event.getScreen() instanceof SettingScreen)
                && !(event.getScreen() instanceof ClickGuiScreen))
        {
            module.fromEvent = true;
            module.disable();
        }
    }

}
