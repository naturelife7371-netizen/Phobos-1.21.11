package me.earth.earthhack.impl.modules.misc.packets;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.combat.surround.Surround;
import me.earth.earthhack.impl.modules.movement.packetfly.PacketFly;
import me.earth.earthhack.impl.modules.player.freecam.Freecam;
import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

final class ListenerPosLook extends
        ModuleListener<Packets, PacketEvent.Receive<PlayerPositionLookS2CPacket>>
{
    private static final ModuleCache<PacketFly> PACKET_FLY =
            Caches.getModule(PacketFly.class);
    private static final ModuleCache<Freecam> FREE_CAM =
            Caches.getModule(Freecam.class);
    private static final ModuleCache<Surround> SURROUND =
            Caches.getModule(Surround.class);

    public ListenerPosLook(Packets module)
    {
        super(module,
                PacketEvent.Receive.class,
                -1000,
                PlayerPositionLookS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<PlayerPositionLookS2CPacket> event)
    {
        if (event.isCancelled()
                || mc.player == null
                || PACKET_FLY.isEnabled()
                || FREE_CAM.isEnabled()
                || !module.fastTeleports.getValue())
        {
            return;
        }

        event.setCancelled(true);
        PlayerPositionLookS2CPacket packet = event.getPacket();

        boolean xFlag   = packet.relatives().contains(PositionFlag.X);
        boolean yFlag   = packet.relatives().contains(PositionFlag.Y);
        boolean zFlag   = packet.relatives().contains(PositionFlag.Z);
        boolean yawFlag = packet.relatives().contains(PositionFlag.Y_ROT);
        boolean pitFlag = packet.relatives().contains(PositionFlag.X_ROT);

        Vec3d change = packet.change().position();
        double x  = change.x     + (xFlag   ? mc.player.getX()          : 0);
        double y  = change.y     + (yFlag   ? mc.player.getY()          : 0);
        double z  = change.z     + (zFlag   ? mc.player.getZ()          : 0);
        float yaw = packet.change().yaw()   + (yawFlag ? mc.player.getYaw()   : 0);
        float pit = packet.change().pitch() + (pitFlag ? mc.player.getPitch() : 0);

        try
        {
            SURROUND.computeIfPresent(s -> s.blockTeleporting = true);
            mc.player.networkHandler.sendPacket(
                new TeleportConfirmC2SPacket(packet.teleportId()));
        }
        finally
        {
            SURROUND.computeIfPresent(s -> s.blockTeleporting = false);
        }

        Managers.ROTATION.setBlocking(true);
        mc.player.networkHandler.sendPacket(
                new PlayerMoveC2SPacket.Full(
                        MathHelper.clamp(x, -3.0E7D, 3.0E7D),
                        y,
                        MathHelper.clamp(z, -3.0E7D, 3.0E7D),
                        yaw,
                        pit,
                        false,
                        false));
        Managers.ROTATION.setBlocking(false);

        if (module.asyncTeleports.getValue())
        {
            execute(x, y, z, yaw, pit, xFlag, yFlag, zFlag);
        }

        mc.execute(() ->
                execute(x, y, z, yaw, pit, xFlag, yFlag, zFlag));

        PacketUtil.loadTerrain();
    }

    private void execute(double x,
                         double y,
                         double z,
                         float yaw,
                         float pitch,
                         boolean xFlag,
                         boolean yFlag,
                         boolean zFlag)
    {
        if (!xFlag || !yFlag || !zFlag)
        {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(
                xFlag ? velocity.x : 0.0,
                yFlag ? velocity.y : 0.0,
                zFlag ? velocity.z : 0.0);
        }

        mc.player.updatePositionAndAngles(x, y, z, yaw, pitch);
        if (SURROUND.isEnabled() && SURROUND.get().teleport.getValue())
        {
            SURROUND.get().startPos = SURROUND.get().getPlayerPos();
        }
    }

}
