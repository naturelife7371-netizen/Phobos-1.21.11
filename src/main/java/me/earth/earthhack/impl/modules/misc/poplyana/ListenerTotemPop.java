package me.earth.earthhack.impl.modules.misc.poplyana;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

final class ListenerTotemPop extends
        ModuleListener<Poplyana, PacketEvent.Receive<EntityStatusS2CPacket>>
{
    ListenerTotemPop(Poplyana module)
    {
        super(module, PacketEvent.Receive.class, EntityStatusS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityStatusS2CPacket> event)
    {
        int status = event.getPacket().getStatus();
        if (status != 35 && status != 3)
        {
            return;
        }

        mc.execute(() ->
        {
            if (mc.world == null)
            {
                return;
            }

            Entity entity = event.getPacket().getEntity(mc.world);
            if (!(entity instanceof PlayerEntity))
            {
                return;
            }

            int pops = Managers.COMBAT.getPops(entity);
            if (status == 35)
            {
                module.onPop(entity, pops + 1);
            }
            else if (pops > 0)
            {
                module.onDeath(entity, pops);
            }
        });
    }
}
