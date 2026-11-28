package me.earth.earthhack.impl.modules.misc.announcer;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.EntityType;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;

import java.util.Comparator;

public class ListenerSpawn
        extends ModuleListener<Announcer, PacketEvent.Receive<EntitySpawnS2CPacket>>
{

    public ListenerSpawn(Announcer module)
    {
        super(module, PacketEvent.Receive.class, EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        if ((event.getPacket().getEntityType() == EntityType.ARROW
                || event.getPacket().getEntityType() == EntityType.END_CRYSTAL)
                && (Math.abs(event.getPacket().getVelocity().x / 8000) > 0.001
                    || Math.abs(event.getPacket().getVelocity().y / 8000) > 0.001
                    || Math.abs(event.getPacket().getVelocity().z / 8000) > 0.001)
                && module.miss.getValue())
        {
            Managers.ENTITIES.getPlayers()
                             .stream()
                             .filter(
                                 player -> player != mc.player && !Managers.FRIENDS.contains(
                                     player)).min(
                        Comparator.comparing(
                            player -> player.squaredDistanceTo(event.getPacket().getX(),
                                                           event.getPacket().getY(),
                                                           event.getPacket().getZ()))).ifPresent(
                        closestPlayer -> module.arrowMap.put(
                            event.getPacket().getEntityId(), closestPlayer));

        }
    }

}
