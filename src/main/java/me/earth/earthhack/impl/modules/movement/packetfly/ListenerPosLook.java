package me.earth.earthhack.impl.modules.movement.packetfly;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.movement.packetfly.util.Mode;
import me.earth.earthhack.impl.modules.movement.packetfly.util.TimeVec;
import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.BlockPos;

final class ListenerPosLook extends
        ModuleListener<PacketFly, PacketEvent.Receive<PlayerPositionLookS2CPacket>>
{
    public ListenerPosLook(PacketFly module)
    {
        super(module, PacketEvent.Receive.class, PlayerPositionLookS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlayerPositionLookS2CPacket> event)
    {
        if (module.mode.getValue() == Mode.Compatibility)
        {
            return;
        }

        PlayerPositionLookS2CPacket packet = event.getPacket();

        if (mc.player.isAlive()
                && module.mode.getValue() != Mode.Setback
                && module.mode.getValue() != Mode.Slow
                && !(mc.currentScreen instanceof ConnectScreen)
                && mc.world.isChunkLoaded(mc.player.getBlockPos()))
        {
            TimeVec vec = module.posLooks.remove(packet.teleportId());
            if (vec != null
                    && vec.x == packet.change().position().x
                    && vec.y == packet.change().position().y
                    && vec.z == packet.change().position().z)
            {
                event.setCancelled(true);
                return;
            }
        }

        module.teleportID.set(packet.teleportId());

        if (module.answer.getValue())
        {
            event.setCancelled(true);
            // The vanilla handler is skipped by the cancellation, so apply
            // the teleport locally and send the ack without rotating.
            mc.execute(() ->
                    PacketUtil.handlePosLook(packet, mc.player, true, false));
            return;
        }

        if (packet.change().yaw() != mc.player.getYaw()
                || packet.change().pitch() != mc.player.getPitch())
        {
            event.setCancelled(true);
            new PlayerPositionLookS2CPacket(
                    packet.teleportId(),
                    packet.change().withRotation(
                            mc.player.getYaw(), mc.player.getPitch()),
                    packet.relatives()).apply(mc.player.networkHandler);
        }
    }

}
