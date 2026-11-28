package me.earth.earthhack.impl.modules.player.freecam;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.player.freecam.mode.CamMode;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;

final class ListenerMotion extends ModuleListener<Freecam, MotionUpdateEvent>
{
    public ListenerMotion(Freecam module)
    {
        super(module, MotionUpdateEvent.class, 99999999/* -99999999 */);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (event.getStage() == Stage.PRE
                && module.mode.getValue() == CamMode.Position)
        {
            HitResult result = mc.crosshairTarget;
            if (result != null)
            {
                float[] rotations = RotationUtil
                        .getRotations(result.getPos().x,
                                      result.getPos().y,
                                      result.getPos().z,
                                      module.getPlayer());

                module.rotate(rotations[0], rotations[1]);
            }

            module.getPlayer().setStackInHand(Hand.MAIN_HAND,
                    mc.player.getMainHandStack());
            module.getPlayer().setStackInHand(Hand.OFF_HAND,
                    mc.player.getOffHandStack());

            event.setX(module.getPlayer().getX());
            event.setY(module.getPlayer().getBoundingBox().minY);
            event.setZ(module.getPlayer().getZ());
            event.setYaw(module.getPlayer().getYaw());
            event.setPitch(module.getPlayer().getPitch());
            event.setOnGround(module.getPlayer().isOnGround());
        }
    }

}
