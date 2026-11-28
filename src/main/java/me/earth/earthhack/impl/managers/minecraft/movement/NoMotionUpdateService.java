package me.earth.earthhack.impl.managers.minecraft.movement;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.events.network.NoMotionUpdateEvent;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.CPacketPlayerListener;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.protocol.c2s.C2SNoMotionUpdateEvent;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Posts a {@link NoMotionUpdateEvent} Event,
 * if onUpdateWalkingPlayer is called,
 * but no PlayerMoveC2SPacket is sent.
 */
public class NoMotionUpdateService extends SubscriberImpl implements Globals
{
    private boolean awaiting;

    public NoMotionUpdateService()
    {
        this.listeners.add(new EventListener<MotionUpdateEvent>(
                MotionUpdateEvent.class, Integer.MIN_VALUE)
        {
            @Override
            public void invoke(MotionUpdateEvent event)
            {
                if (event.isCancelled())
                {
                    return;
                }

                if (event.getStage() == Stage.PRE)
                {
                    setAwaiting(true);
                }
                else
                {
                    if (isAwaiting())
                    {
                        NoMotionUpdateEvent noMotionUpdate =
                            new NoMotionUpdateEvent();
                        Bus.EVENT_BUS.post(noMotionUpdate);
                        if (!noMotionUpdate.isCancelled()
                            && PingBypassModule.CACHE.isEnabled()
                            && !PingBypassModule.CACHE.get().isOld()
                            && mc.player != null) {
                            mc.player.networkHandler.sendPacket(
                                new C2SNoMotionUpdateEvent());
                        }
                    }

                    setAwaiting(false);
                }
            }
        });
        this.listeners.addAll(new CPacketPlayerListener()
        {
            @Override
            protected void onPacket
                    (PacketEvent.Send<PlayerMoveC2SPacket> event)
            {
                setAwaiting(false);
            }

            @Override
            protected void onPosition
                    (PacketEvent.Send<PlayerMoveC2SPacket.PositionAndOnGround> event)
            {
                setAwaiting(false);
            }

            @Override
            protected void onRotation
                    (PacketEvent.Send<PlayerMoveC2SPacket.LookAndOnGround> event)
            {
                setAwaiting(false);
            }

            @Override
            protected void onPositionRotation
                    (PacketEvent.Send<PlayerMoveC2SPacket.Full> event)
            {
                setAwaiting(false);
            }
        }.getListeners());
    }

    public void setAwaiting(boolean awaiting)
    {
        this.awaiting = awaiting;
    }

    public boolean isAwaiting()
    {
        return awaiting;
    }

}
