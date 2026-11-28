package me.earth.earthhack.impl.modules.client.pingbypass.submodules.sautocrystal;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.Swing;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

/**
 * In order to communicate with the PingBypass we use already
 * existing packets. EntitySpawnS2CPacket is a good candidate
 * as it allows us to transmit a position with an id.
 */
final class ListenerRenderPos extends ModuleListener<
        ServerAutoCrystal, PacketEvent.Receive<EntitySpawnS2CPacket>>
{
    public ListenerRenderPos(ServerAutoCrystal module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MAX_VALUE,
                EntitySpawnS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<EntitySpawnS2CPacket> event)
    {
        EntitySpawnS2CPacket packet = event.getPacket();
        if (packet.getEntityId() == -1337)
        {
            mc.execute(() ->
            {
                if (packet.getEntityData() == -1337)
                {
                    module.renderPos = new BlockPos((int) packet.getX(), (int) packet.getY(), (int) packet.getZ());
                }
                else if (packet.getEntityData() == -1338 && mc.player != null)
                {
                    Swing.Client.swing(Hand.MAIN_HAND);
                }
            });

            event.setCancelled(true);
        }
    }

}
