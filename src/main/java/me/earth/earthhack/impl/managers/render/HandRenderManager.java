package me.earth.earthhack.impl.managers.render;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityRenderer;
import me.earth.earthhack.impl.event.events.render.RenderItemInFirstPersonEvent;
import me.earth.earthhack.impl.event.events.render.WorldRenderEvent;
import me.earth.earthhack.impl.util.render.RenderAdapter;

public class HandRenderManager extends SubscriberImpl implements Globals
{

    public boolean renderHandsLate = false;
    public boolean forceRender = false;

    public HandRenderManager() 
    {
        this.listeners.add(new EventListener<WorldRenderEvent>(WorldRenderEvent.class, Integer.MAX_VALUE)
        {

            @Override
            public void invoke(WorldRenderEvent event)
            {
                if (renderHandsLate)
                {
                    forceRender = true;
                    ((IEntityRenderer) mc.gameRenderer)
                            .invokeRenderHand(RenderAdapter.partialTicks(), 2);
                    forceRender = false;
                }
            }

        });

        this.listeners.add(new EventListener<RenderItemInFirstPersonEvent>(RenderItemInFirstPersonEvent.class, Integer.MIN_VALUE)
        {

            @Override
            public void invoke(RenderItemInFirstPersonEvent event)
            {
                if (renderHandsLate
                        && !forceRender)
                {
                    event.setCancelled(true);
                }
            }

        });
    }

}
