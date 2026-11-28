package me.earth.earthhack.impl.modules.render.trails;

import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.breadcrumbs.util.Trace;
import me.earth.earthhack.impl.util.animation.AnimationMode;
import me.earth.earthhack.impl.util.animation.TimeAnimation;
import net.minecraft.entity.EntityType;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;

final class ListenerSpawnObject extends ModuleListener<Trails, PacketEvent.Receive<EntitySpawnS2CPacket>> {

    public ListenerSpawnObject(Trails module) {
        super(module, PacketEvent.Receive.class, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event) {
        if ((module.pearls.getValue() && event.getPacket().getEntityType() == EntityType.ENDER_PEARL)
                || (module.arrows.getValue() && event.getPacket().getEntityType() == EntityType.ARROW)
                || (module.snowballs.getValue() && event.getPacket().getEntityType() == EntityType.SNOWBALL)) {
            Earthhack.getLogger().info(event.getPacket().getEntityId());
            TimeAnimation animation = new TimeAnimation(module.time.getValue() * 1000, 0, module.color.getAlpha(), false, AnimationMode.LINEAR);
            animation.stop();
            module.ids.put(event.getPacket().getEntityId(), animation);
            module.traceLists.put(event.getPacket().getEntityId(), new ArrayList<>());
            module.traces.put(event.getPacket().getEntityId(), new Trace(0,
                    null,
                    mc.world.getRegistryKey(),
                    new Vec3d(event.getPacket().getX(), event.getPacket().getY(), event.getPacket().getZ()),
                    new ArrayList<>()));
        }
    }

}
