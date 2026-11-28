package me.earth.earthhack.impl.util.minecraft;

import me.earth.earthhack.api.util.interfaces.Globals;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Should detect the players that packetfly slightly into a block to get less
 * damage.
 */
public class PhaseUtil implements Globals {
    // TODO: we could also use pushOutOfBlocks???
    public static boolean isPhasing(PlayerEntity entity, PushMode mode) {
        if (mode == PushMode.None) {
            Vec3d pos = entity.getSyncedPos();
            float width = entity.getWidth() / 2.0f;
            Box bb = new Box(
                pos.x - width,
                pos.y,
                pos.z - width,
                pos.x + width,
                pos.y + entity.getHeight(),
                pos.z + width
            );

            // density on slabs is lower 1.0 lol
            return DamageUtil.getBlockDensity(
                pos, bb, mc.world, false, false, false, false) < 1.0f;
        }

        MotionTracker tracker = new MotionTracker(mc.world, entity);
        tracker.resetMotion();
        tracker.shrinkPush = true;
        tracker.pushOutOfBlocks(mode);
        return tracker.motionX != 0.0
            || tracker.motionY != 0.0
            || tracker.motionZ != 0.0;
    }

}
