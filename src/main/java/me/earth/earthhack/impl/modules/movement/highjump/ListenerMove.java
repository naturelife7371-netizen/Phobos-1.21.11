package me.earth.earthhack.impl.modules.movement.highjump;

import me.earth.earthhack.impl.event.events.movement.MoveEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;

final class ListenerMove extends ModuleListener<HighJump, MoveEvent>
{
    public ListenerMove(HighJump module)
    {
        super(module, MoveEvent.class);
    }

    @Override
    public void invoke(MoveEvent event)
    {
        if (!Managers.NCP.passed(module.lagTime.getValue())
                || !mc.player.input.playerInput.jump()
                || module.onGround.getValue() && !mc.player.isOnGround())
        {
            return;
        }

        if (module.explosions.getValue() || module.velocity.getValue())
        {
            if (module.motionY < module.minY.getValue())
            {
                return;
            }

            if (!module.timer.passed(module.delay.getValue()))
            {
                mc.player.setVelocity(mc.player.getVelocity().x,
                        module.constant.getValue()
                                ? module.height.getValue()
                                : module.motionY * module.factor.getValue(),
                        mc.player.getVelocity().z);

                if (mc.player.getVelocity().y < 0.42f)
                {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42f, mc.player.getVelocity().z);
                }

                event.setY(mc.player.getVelocity().y);
                return;
            }
        }

        if (module.onlySpecial.getValue())
        {
            return;
        }

        mc.player.setVelocity(mc.player.getVelocity().x, module.height.getValue(), mc.player.getVelocity().z);
        event.setY(mc.player.getVelocity().y);
    }

}
