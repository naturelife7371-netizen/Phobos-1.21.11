package me.earth.earthhack.impl.modules.combat.autocrystal;

import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayer;
import me.earth.earthhack.impl.util.minecraft.MotionTracker;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;

public class HelperEntityBlocksPlace {
    private final AutoCrystal module;

    public HelperEntityBlocksPlace(AutoCrystal module) {
        this.module = module;
    }

    public boolean blocksBlock(Box bb, Entity entity) {
        if (entity instanceof IEntityPlayer
            && module.blockExtrapol.getValue() != 0) {
            MotionTracker tracker =
                ((IEntityPlayer) entity).getBlockMotionTracker();
            if (tracker != null && tracker.active) {
                switch (module.blockExtraMode.getValue()) {
                    case Extrapolated:
                        return tracker.getBoundingBox().intersects(bb);
                    case Pessimistic:
                        return tracker.getBoundingBox().intersects(bb)
                            || entity.getBoundingBox().intersects(bb);
                    case Optimistic:
                    default:
                        return tracker.getBoundingBox().intersects(bb)
                            && entity.getBoundingBox().intersects(bb);
                }
            }
        }

        return entity.getBoundingBox().intersects(bb);
    }

}
