package me.earth.earthhack.impl.core.ducks.entity;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.impl.util.minecraft.MotionTracker;
import net.minecraft.entity.data.TrackedData;

public interface IEntityPlayer {
    TrackedData<Float> getAbsorption();

    GameProfile getGameProfile();

    void setGameProfile(GameProfile gameProfile);

    void setMotionTracker(MotionTracker motionTracker);

    MotionTracker getMotionTracker();

    void setBreakMotionTracker(MotionTracker motionTracker);

    MotionTracker getBreakMotionTracker();

    void setBlockMotionTracker(MotionTracker motionTracker);

    MotionTracker getBlockMotionTracker();

    int getTicksWithoutMotionUpdate();

    void setTicksWithoutMotionUpdate(int ticksWithoutMotionUpdate);

    /**
     * Overrides the value returned by
     * {@code PlayerEntity.getOffGroundSpeed()}.
     *
     * @param jumpMovementFactor the off ground movement factor
     */
    void setJumpMovementFactor(float jumpMovementFactor);

    /**
     * Restores the legacy default off ground movement factor.
     */
    void resetJumpMovementFactor();

}
