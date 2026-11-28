package me.earth.earthhack.impl.modules.misc.nosoundlag;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;

final class ListenerSound extends
        ModuleListener<NoSoundLag, PacketEvent.Receive<PlaySoundS2CPacket>>
{
    public ListenerSound(NoSoundLag module)
    {
        super(module, PacketEvent.Receive.class, PlaySoundS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlaySoundS2CPacket> event)
    {
        if (module.sounds.getValue()
                && NoSoundLag.SOUNDS.contains(event.getPacket().getSound().value()))
        {
            event.setCancelled(true);
        }
    }

}
