package me.earth.earthhack.impl.modules.render.crystalscale;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.animation.AnimationMode;
import me.earth.earthhack.impl.util.animation.TimeAnimation;
import net.minecraft.entity.EntityType;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;

final class ListenerSpawnObject extends
        ModuleListener<CrystalScale, PacketEvent.Receive<EntitySpawnS2CPacket>>
{
    public ListenerSpawnObject(CrystalScale module)
    {
        super(module, PacketEvent.Receive.class, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        if (event.getPacket().getEntityType() == EntityType.END_CRYSTAL)
        {
            module.scaleMap.put(event.getPacket().getEntityId(),
                    new TimeAnimation(
                            module.time.getValue(), 0.1f,
                            module.scale.getValue(),
                            false,
                            AnimationMode.LINEAR));
        }
    }

}
