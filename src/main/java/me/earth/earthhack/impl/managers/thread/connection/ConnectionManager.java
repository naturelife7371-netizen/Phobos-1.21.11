package me.earth.earthhack.impl.managers.thread.connection;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.ConnectionEvent;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.managers.thread.lookup.LookUp;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;

import java.util.Objects;
import java.util.UUID;

/**
 * This Manager posts {@link ConnectionEvent}s.
 */
public class ConnectionManager extends SubscriberImpl implements Globals
{
    public ConnectionManager()
    {
        this.listeners.add(
        new EventListener<PacketEvent.Receive<PlayerListS2CPacket>>(
                        PacketEvent.Receive.class, PlayerListS2CPacket.class)
        {
            @Override
            public void invoke(
                    PacketEvent.Receive<PlayerListS2CPacket> event)
            {
                onEvent(event);
            }
        });
    }

    private void onEvent(PacketEvent.Receive<PlayerListS2CPacket> event)
    {
        PlayerListS2CPacket packet = event.getPacket();
        if (mc.world == null
                || (!packet.getActions().contains(
                        PlayerListS2CPacket.Action.ADD_PLAYER)
                    && !packet.getActions().contains(
                        PlayerListS2CPacket.Action.UPDATE_LISTED)))
        {
            return;
        }

        packet.getEntries()
                .stream()
                .filter(Objects::nonNull)
                .filter(data ->
                        data.profile() != null
                            && (data.profile().name() != null
                                && !data.profile().name().isEmpty()
                                || data.profile().id() != null))
                .forEach(data ->
                {
                    if (packet.getActions().contains(
                            PlayerListS2CPacket.Action.ADD_PLAYER))
                    {
                        onAdd(data);
                    }

                    // 1.12's REMOVE_PLAYER became UPDATE_LISTED with false.
                    if (packet.getActions().contains(
                            PlayerListS2CPacket.Action.UPDATE_LISTED)
                            && !data.listed())
                    {
                        onRemove(data);
                    }
                });
    }

    private void onAdd(PlayerListS2CPacket.Entry data)
    {
        if (Bus.EVENT_BUS.hasSubscribers(ConnectionEvent.Join.class))
        {
            UUID uuid = data.profileId();
            String packetName = data.profile().name();
            PlayerEntity player = mc.world.getPlayerAnyDimension(uuid);

            if (packetName == null && player == null)
            {
                Managers.LOOK_UP.doLookUp(
                    new LookUp(LookUp.Type.NAME, uuid)
                    {
                        @Override
                        public void onSuccess()
                        {
                            Bus.EVENT_BUS.post(new ConnectionEvent
                                                       .Join(name, uuid, null));
                        }

                        @Override
                        public void onFailure()
                        {
                            /* Don't post an event. */
                        }
                    });

                return;
            }

            Bus.EVENT_BUS.post(
                    new ConnectionEvent.Join(packetName, uuid, player));
        }
    }

    private void onRemove(PlayerListS2CPacket.Entry data)
    {
        if (Bus.EVENT_BUS.hasSubscribers(ConnectionEvent.Leave.class))
        {
            UUID uuid = data.profileId();
            String packetName = data.profile().name();
            PlayerEntity player = mc.world.getPlayerAnyDimension(uuid);

            if (packetName == null && player == null)
            {
                Managers.LOOK_UP.doLookUp(
                        new LookUp(LookUp.Type.NAME, uuid)
                        {
                            @Override
                            public void onSuccess()
                            {
                                Bus.EVENT_BUS.post(new ConnectionEvent
                                        .Leave(name, uuid, null));
                            }

                            @Override
                            public void onFailure()
                            {
                                /* Don't post an event. */
                            }
                        });

                return;
            }

            Bus.EVENT_BUS.post(
                    new ConnectionEvent.Leave(packetName, uuid, player));
        }
    }

}
