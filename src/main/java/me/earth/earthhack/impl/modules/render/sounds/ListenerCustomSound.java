package me.earth.earthhack.impl.modules.render.sounds;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.sounds.util.CustomSound;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;

final class ListenerCustomSound extends
        ModuleListener<Sounds, PacketEvent.Receive<PlaySoundS2CPacket>>
{
    public ListenerCustomSound(Sounds module)
    {
        super(module, PacketEvent.Receive.class, PlaySoundS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlaySoundS2CPacket> event)
    {
        boolean cancelled = event.isCancelled();
        if (module.client.getValue()
            || !module.custom.getValue()
            || cancelled && !module.cancelled.getValue()
            || !module.isValid(event.getPacket().getSound().value().id().toString()))
        {
            return;
        }

        PlaySoundS2CPacket packet = event.getPacket();
        String s = packet.getSound().value().id().toString();
        module.sounds.put(new CustomSound(packet.getX(),
                                          packet.getY(),
                                          packet.getZ(),
                                          (cancelled ? "Cancelled: " : "") + s),
                          System.currentTimeMillis());
    }

}
