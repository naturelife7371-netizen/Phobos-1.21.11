package me.earth.earthhack.impl.modules.movement.phase;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.movement.phase.mode.PhaseMode;

/**
 * Throws a Pearl in the direction the player is looking, without requiring
 * the pearl to be held in the main hand. Rotation is synchronised with the
 * movement packet exactly like MiddleClickPearl does.
 */
final class ListenerPearl
        extends ModuleListener<Phase, MotionUpdateEvent>
{
    ListenerPearl(Phase module)
    {
        super(module, MotionUpdateEvent.class, Integer.MIN_VALUE);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (module.pearlRunnable == null
                || module.mode.getValue() != PhaseMode.Pearl
                || mc.player == null)
        {
            return;
        }

        if (event.getStage() == Stage.PRE)
        {
            event.setYaw(mc.player.getYaw());
            // Aim at the legs/feet by default; Pearl-Pitch can still be
            // lowered in the GUI for a longer, head-level throw.
            event.setPitch(module.pearlPitch.getValue());
            Managers.ROTATION.setBlocking(true);
            return;
        }

        Managers.ROTATION.setBlocking(false);
        module.pearlRunnable.run();
        module.pearlRunnable = null;
    }
}
