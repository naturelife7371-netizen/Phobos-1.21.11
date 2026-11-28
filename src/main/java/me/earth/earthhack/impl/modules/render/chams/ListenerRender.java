package me.earth.earthhack.impl.modules.render.chams;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;

/**
 * The archived listener guarded both of its render passes with {@code if
 * (false)}, so it never emitted geometry. The listener is retained to preserve
 * the module's listener list and event contract.
 */
public class ListenerRender
        extends ModuleListener<Chams, Render3DEvent>
{
    public ListenerRender(Chams module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        // No archived pass was reachable.
    }
}
