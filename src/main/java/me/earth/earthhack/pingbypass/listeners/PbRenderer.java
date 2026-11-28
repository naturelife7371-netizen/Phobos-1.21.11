package me.earth.earthhack.pingbypass.listeners;

import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.LambdaListener;
import me.earth.earthhack.impl.modules.combat.autocrystal.util.TimeStamp;
import me.earth.earthhack.impl.util.render.mutables.BBRender;
import me.earth.earthhack.impl.util.render.mutables.MutableBB;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CRenderPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

public class PbRenderer extends SubscriberImpl implements Globals {
    private final Map<Box, Render> renders = new HashMap<>();
    private final MutableBB bb = new MutableBB();

    public PbRenderer() {
        this.listeners.add(new LambdaListener<>(
            TickEvent.class, event -> renders.entrySet().removeIf(e -> System.currentTimeMillis() - e.getValue().getTimeStamp() >= 250)));
        this.listeners.add(new LambdaListener<>(Render3DEvent.class, e -> {
            Vec3d pos = e.camera().getCameraPos();
            for (Render render : renders.values()) {
                Box b = render.packet.getBb();
                bb.setBB(
                    b.minX - pos.x,
                    b.minY - pos.y,
                    b.minZ - pos.z,
                    b.maxX - pos.x,
                    b.maxY - pos.y,
                    b.maxZ - pos.z);

                BBRender.renderBox(bb, render.packet.getColor(), render.packet.getOutLine(), 1.5f);
            }
        }));
    }

    public void addRender(S2CRenderPacket packet) {
        renders.put(packet.getBb(), new Render(packet));
    }

    private static final class Render extends TimeStamp {
        private final S2CRenderPacket packet;

        private Render(S2CRenderPacket packet) {
            this.packet = packet;
        }
    }

}
