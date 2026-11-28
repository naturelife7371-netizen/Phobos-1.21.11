package me.earth.earthhack.impl.managers.minecraft.movement;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;

/**
 * Manages the last {@link ClientCommandC2SPacket} packets sent to the server.
 * TODO: serverSneakState and serverSprintState in UpdateWalkingPlayer?
 */
public class ActionManager extends SubscriberImpl
{
    private volatile boolean sneaking;
    private volatile boolean sprinting;

    public ActionManager()
    {
        this.listeners.add(
            new EventListener<PacketEvent.Post<ClientCommandC2SPacket>>
                    (PacketEvent.Post.class, ClientCommandC2SPacket.class)
        {
            @Override
            public void invoke(PacketEvent.Post<ClientCommandC2SPacket> event)
            {
                switch (event.getPacket().getMode())
                {
                    case START_SPRINTING:
                        sprinting = true;
                        break;
                    case STOP_SPRINTING:
                        sprinting = false;
                        break;
                    default:
                }
            }
        });
        // Sneaking is sent through PlayerInput instead of ClientCommand.
        this.listeners.add(
            new EventListener<PacketEvent.Post<PlayerInputC2SPacket>>
                    (PacketEvent.Post.class, PlayerInputC2SPacket.class)
        {
            @Override
            public void invoke(PacketEvent.Post<PlayerInputC2SPacket> event)
            {
                sneaking = event.getPacket().input().sneak();
            }
        });
    }

    /**
     * @return <tt>true</tt> if we are sprinting on the server.
     */
    public boolean isSprinting()
    {
        return sprinting;
    }

    /**
     * @return <tt>true</tt> if we are sneaking on the server.
     */
    public boolean isSneaking()
    {
        return sneaking;
    }

}
