package me.earth.earthhack.impl.modules.combat.surround;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

final class ListenerRender extends ModuleListener<Surround, Render3DEvent> {
    public ListenerRender(Surround module) {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event) {
        if (!module.render.getValue() || mc.world == null) return;
        BlockPos[] positions;
        try {
            positions = module.targets.toArray(new BlockPos[0]);
        } catch (Exception e) {
            return;
        }
        for (BlockPos pos : positions) {
            if (pos == null) continue;
            Box bb = Interpolation.interpolatePos(pos, 1.0f);
            RenderUtil.renderBox(bb, module.renderColor.getValue(), module.outlineColor.getValue(), 1.5f);
        }
    }
}
