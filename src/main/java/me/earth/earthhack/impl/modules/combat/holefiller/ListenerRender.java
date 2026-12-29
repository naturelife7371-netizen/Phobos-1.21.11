package me.earth.earthhack.impl.modules.combat.holefiller;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.List;

final class ListenerRender extends ModuleListener<HoleFiller, Render3DEvent> {
    public ListenerRender(HoleFiller module) {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event) {
        if (!module.render.getValue() || mc.world == null) return;
        renderList(module.unsafes);
        renderList(module.safes);
        renderList(module.longs);
        renderList(module.bigs);
    }

    private void renderList(List<BlockPos> list) {
        if (list == null || list.isEmpty()) return;
        for (BlockPos pos : list) {
            if (pos == null) continue;
            Box bb = Interpolation.interpolatePos(pos, 1.0f);
            RenderUtil.renderBox(bb, module.renderColor.getValue(), module.outlineColor.getValue(), 1.5f);
            RenderUtil.drawBox(bb, module.outlineColor.getValue());
        }
    }
}
