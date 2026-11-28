package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

import java.util.List;

final class ListenerSound extends
        ModuleListener<Packets, PacketEvent.Receive<PlaySoundS2CPacket>>
{
    public ListenerSound(Packets module)
    {
        super(module, PacketEvent.Receive.class, PlaySoundS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlaySoundS2CPacket> event)
    {
        if (module.fastSetDead.getValue() && mc.player != null)
        {
            PlaySoundS2CPacket packet = event.getPacket();
            if (packet.getCategory() == SoundCategory.BLOCKS
                    && packet.getSound().value() == SoundEvents.ENTITY_GENERIC_EXPLODE.value())
            {
                List<Entity> entities = Managers.ENTITIES.getEntities();
                if (entities != null)
                {
                    Managers.SET_DEAD.removeCrystals(
                            new Vec3d(packet.getX(),
                                      packet.getY(),
                                      packet.getZ()),
                            11.0f,
                            entities);
                }
            }
        }
    }

}
