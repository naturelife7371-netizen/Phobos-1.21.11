package me.earth.earthhack.impl.modules.combat.killaura;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;

final class ListenerRender extends ModuleListener<KillAura, Render3DEvent> {
    public ListenerRender(KillAura module) {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event) {
        if (!module.render.getValue() || mc.world == null) return;
        Entity t = module.target;
        if (t == null || t.isRemoved()) return;

        double x = Interpolation.interpolateLastTickPos(t.getX(), t.lastX) - Interpolation.getRenderPosX();
        double y = Interpolation.interpolateLastTickPos(t.getY(), t.lastY) - Interpolation.getRenderPosY();
        double z = Interpolation.interpolateLastTickPos(t.getZ(), t.lastZ) - Interpolation.getRenderPosZ();
        Box bb = t.getBoundingBox().offset(x - t.getX(), y - t.getY(), z - t.getZ());
        RenderUtil.renderBox(bb, module.renderColor.getValue(), module.renderColor.getValue(), 1.5f);
    }
}
