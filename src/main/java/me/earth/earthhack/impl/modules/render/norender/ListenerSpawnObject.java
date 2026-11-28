package me.earth.earthhack.impl.modules.render.norender;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;

final class ListenerSpawnObject extends
        ModuleListener<NoRender, PacketEvent.Receive<EntitySpawnS2CPacket>>
{
    public ListenerSpawnObject(NoRender module)
    {
        super(module, PacketEvent.Receive.class, -10, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        if (event.isCancelled()
            || !module.items.getValue()
            || event.getPacket().getEntityType() != EntityType.ITEM)
        {
            return;
        }

        EntitySpawnS2CPacket p = event.getPacket();
        Entity e = new ItemEntity(mc.world, p.getX(), p.getY(), p.getZ(), ItemStack.EMPTY);
        e.setPos(p.getX(), p.getY(), p.getZ());
        e.setPitch((p.getPitch() * 360) / 256.0f);
        e.setYaw((p.getYaw() * 360) / 256.0f);

        e.setId(p.getEntityId());
        e.setUuid(p.getUuid());

        if (p.getEntityData() > 0)
        {
            e.setVelocity(p.getVelocity().x / 8000.0,
                          p.getVelocity().y / 8000.0,
                          p.getVelocity().z / 8000.0);
        }

        event.setCancelled(true);
        mc.execute(() ->
        {
            Managers.SET_DEAD.setDeadCustom(e, Long.MAX_VALUE);
            module.ids.add(p.getEntityId());
        });
    }

}
