package me.earth.earthhack.impl.modules.movement.noslowdown;

import me.earth.earthhack.impl.event.events.movement.MovementInputEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.MovementInput;

final class ListenerInput extends ModuleListener<NoSlowDown, MovementInputEvent>
{
    public ListenerInput(NoSlowDown module)
    {
        super(module, MovementInputEvent.class);
    }

    @Override
    public void invoke(MovementInputEvent event)
    {
        MovementInput input = event.getInput();
        if (module.items.getValue()
                && module.input.getValue()
                && event.isPlayerInput()
                && mc.player.isUsingItem()
                && !mc.player.hasVehicle())
        {
            input.moveStrafe /= 0.2F;
            input.moveForward /= 0.2F;
        }
    }

}
