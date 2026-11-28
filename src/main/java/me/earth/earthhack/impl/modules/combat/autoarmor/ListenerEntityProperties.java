package me.earth.earthhack.impl.modules.combat.autoarmor;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.s2c.play.EntityAttributesS2CPacket;

final class ListenerEntityProperties extends
        ModuleListener<AutoArmor, PacketEvent.Receive<EntityAttributesS2CPacket>>
{
    public ListenerEntityProperties(AutoArmor module)
    {
        super(module, PacketEvent.Receive.class, EntityAttributesS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntityAttributesS2CPacket> event)
    {
        ClientPlayerEntity player = mc.player;
        if (player != null
                && event.getPacket().getEntityId() == player.getId())
        {
            for (EntityAttributesS2CPacket.Entry snapShot :
                    event.getPacket().getEntries())
            {
                if (snapShot.attribute().equals(EntityAttributes.ARMOR))
                {
                    // TODO: might not required anymore
                    module.propertyTimer.reset();
                    break;
                }
            }
        }
    }

}
