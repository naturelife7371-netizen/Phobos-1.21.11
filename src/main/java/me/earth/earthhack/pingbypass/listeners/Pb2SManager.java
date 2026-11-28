package me.earth.earthhack.pingbypass.listeners;

import com.google.common.collect.Sets;
import io.netty.util.internal.ConcurrentSet;
import me.earth.earthhack.api.event.bus.SubscriberImpl;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.LambdaListener;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.ClientOptionsC2SPacket;
import net.minecraft.network.packet.c2s.play.AdvancementTabC2SPacket;
import net.minecraft.network.packet.c2s.play.BoatPaddleStateC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;

import java.util.Set;

public class Pb2SManager extends SubscriberImpl implements Globals {
    private final ThreadLocal<Boolean> allow = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private final Set<Packet<?>> authorized = new ConcurrentSet<>();
    private final Set<Class<?>> blackList = Sets.newHashSet(
        // TODO: option to switch, pingbypass is now allowed to move
        PlayerMoveC2SPacket.class, PlayerMoveC2SPacket.PositionAndOnGround.class,
        PlayerMoveC2SPacket.Full.class, PlayerMoveC2SPacket.LookAndOnGround.class,
        TeleportConfirmC2SPacket.class, PlayerInputC2SPacket.class, VehicleMoveC2SPacket.class,
        BoatPaddleStateC2SPacket.class, ClientOptionsC2SPacket.class, net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket.class,
        UpdatePlayerAbilitiesC2SPacket.class, ClientCommandC2SPacket.class, AdvancementTabC2SPacket.class, //?
        CloseHandledScreenC2SPacket.class
        // TODO: ClientCommandC2SPacket?
        // TODO: Some CustomPayloads?
    );

    public Pb2SManager() {
        allow.set(false);
        this.listeners.add(new LambdaListener<>(PacketEvent.Send.class, Integer.MAX_VALUE - 1, event -> {
            if (isUnAuthorized(event.getPacket()) && PingBypass.isConnected() && blackList.contains(event.getPacket().getClass()) && noThreadLocalFlag()) {
                event.setCancelled(true);
            }
        }));

        this.listeners.add(new LambdaListener<>(TickEvent.class, event -> {
            if (!event.isSafe()) {
                authorized.clear();
            }
        }));
    }

    public boolean isUnAuthorized(Packet<?> packet) {
        return !authorized.remove(packet);
    }

    public boolean noThreadLocalFlag() {
        return !allow.get();
    }

    public void allowAllOnThisThread(boolean allow) {
        this.allow.set(allow);
    }

    public void authorize(Packet<?> packet) {
        if (PingBypass.isConnected()) {
            authorized.add(packet);
        }
    }

}
