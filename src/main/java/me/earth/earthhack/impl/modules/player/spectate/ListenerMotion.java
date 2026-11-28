package me.earth.earthhack.impl.modules.player.spectate;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import net.minecraft.util.hit.HitResult;

final class ListenerMotion extends ModuleListener<Spectate, MotionUpdateEvent>
{
    public ListenerMotion(Spectate module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (event.getStage() == Stage.PRE && module.rotate.getValue())
        {
            HitResult r = mc.crosshairTarget;
            if (r != null
                    && r.getType() != HitResult.Type.MISS
                    && r.getPos() != null)
            {
                float[] rotations = RotationUtil.getRotations(r.getPos().x,
                                                              r.getPos().y,
                                                              r.getPos().z,
                                                              mc.player);
                event.setYaw(rotations[0]);
                event.setPitch(rotations[1]);
            }
        }
    }

}
