package me.earth.earthhack.impl.modules.movement.phase;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;

public class ListenerSneak
        extends ModuleListener<Phase, PacketEvent.Send<PlayerInputC2SPacket>>
{
    public ListenerSneak(Phase module)
    {
        super(module, PacketEvent.Send.class, PlayerInputC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<PlayerInputC2SPacket> event)
    {
        if (event.getPacket().input().sneak()
                && module.isPhasing()
                && module.cancelSneak.getValue()
                && mc.options.sneakKey.isPressed())
        {
            event.setCancelled(true);
        }
    }
}
