package me.earth.earthhack.impl.modules.render.holeesp.invalidation;

import net.minecraft.util.math.BlockPos;

public class MutPos extends BlockPos.Mutable {
    public void incrementX(int by) {
        this.move(by, 0, 0);
    }

    public void incrementY(int by) {
        this.move(0, by, 0);
    }

    public void incrementZ(int by) {
        this.move(0, 0, by);
    }

}
