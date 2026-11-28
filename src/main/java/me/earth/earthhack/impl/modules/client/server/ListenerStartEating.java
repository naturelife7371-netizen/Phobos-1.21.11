package me.earth.earthhack.impl.modules.client.server;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.client.server.protocol.Protocol;
import me.earth.earthhack.impl.modules.client.server.protocol.ProtocolUtil;
import me.earth.earthhack.impl.modules.client.server.util.ServerMode;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;

import java.io.IOException;

final class ListenerStartEating extends
        ModuleListener<ServerModule, PacketEvent.Send<PlayerInteractItemC2SPacket>>
{
    public ListenerStartEating(ServerModule module)
    {
        super(module,
                PacketEvent.Send.class,
                Integer.MIN_VALUE,
                PlayerInteractItemC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<PlayerInteractItemC2SPacket> event)
    {
        if (event.isCancelled()
            || module.currentMode == ServerMode.Client
            || !module.sync.getValue()
            || !(mc.player.getStackInHand(event.getPacket().getHand())
                          .contains(net.minecraft.component.DataComponentTypes.FOOD)))
        {
            return;
        }

        module.isEating = true;
        byte[] packet = new byte[9];
        ProtocolUtil.addInt(Protocol.EATING, packet);
        ProtocolUtil.addInt(1, packet, 4);
        packet[8] = Byte.MIN_VALUE;
        try
        {
            module.connectionManager.send(packet);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

}
