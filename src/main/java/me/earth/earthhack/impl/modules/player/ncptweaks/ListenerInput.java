package me.earth.earthhack.impl.modules.player.ncptweaks;

import me.earth.earthhack.impl.event.events.movement.MovementInputEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;

final class ListenerInput extends ModuleListener<NCPTweaks, MovementInputEvent>
{
    public ListenerInput(NCPTweaks module)
    {
        super(module, MovementInputEvent.class);
    }

    @Override
    public void invoke(MovementInputEvent event)
    {
        if (module.sneakEat.getValue())
        {
            if (mc.options.useKey.isPressed()
                && mc.player.getActiveItem().contains(net.minecraft.component.DataComponentTypes.FOOD))
            {
                event.getInput().sneak = true;
                if (module.stopSpeed.getValue())
                {
                    module.speedStopped = true;
                }

                return;
            }
        }

        module.speedStopped = false;
    }

}
