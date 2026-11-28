package me.earth.earthhack.impl.modules.player.freecam;

import me.earth.earthhack.impl.event.events.misc.UpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import net.minecraft.util.math.Vec3d;

final class ListenerUpdate extends ModuleListener<Freecam, UpdateEvent>
{
    public ListenerUpdate(Freecam module)
    {
        super(module, UpdateEvent.class);
    }

    @Override
    public void invoke(UpdateEvent event)
    {
        mc.player.noClip = true;
        mc.player.setVelocity(0, 0, 0);
        double[] dir = MovementUtil.strafe(module.speed.getValue());
        if (mc.player.input.playerInput.left() || mc.player.input.playerInput.right()
                || mc.player.input.playerInput.forward() || mc.player.input.playerInput.backward())
        {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(dir[0], velocity.y, dir[1]);
        }
        else
        {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(0, velocity.y, 0);
        }

        mc.player.setSprinting(false);

        if (mc.options.jumpKey.isPressed())
        {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x, velocity.y + module.speed.getValue(), velocity.z);
        }

        if (mc.options.sneakKey.isPressed())
        {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(velocity.x, velocity.y - module.speed.getValue(), velocity.z);
        }
    }

}
