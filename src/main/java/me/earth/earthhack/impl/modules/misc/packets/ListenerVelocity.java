package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;

final class ListenerVelocity extends
        ModuleListener<Packets, PacketEvent.Receive<EntityVelocityUpdateS2CPacket>>
{
    private static final SettingCache
        <Boolean, BooleanSetting, Management> ACTIVE =
        Caches.getSetting(Management.class, BooleanSetting.class, "MotionService", true);

    public ListenerVelocity(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                EntityVelocityUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityVelocityUpdateS2CPacket> event)
    {
        if (event.isCancelled() || !module.fastVelocity.getValue())
        {
            return;
        }

        EntityVelocityUpdateS2CPacket packet = event.getPacket();
        PlayerEntity player = mc.player;
        if (player == null || player.getId() == packet.getEntityId())
        {
            return;
        }

        Entity entity = Managers.ENTITIES.getEntity(packet.getEntityId());
        if (entity != null && !(ACTIVE.getValue() && entity instanceof PlayerEntity))
        {
            event.setCancelled(module.cancelVelocity.getValue());
            entity.setVelocity(packet.getVelocity().x / 8000.0,
                               packet.getVelocity().y / 8000.0,
                               packet.getVelocity().z / 8000.0);
        }
    }

}
