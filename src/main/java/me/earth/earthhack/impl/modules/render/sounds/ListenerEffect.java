package me.earth.earthhack.impl.modules.render.sounds;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.render.sounds.util.CoordLogger;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.util.math.MathHelper;

final class ListenerEffect extends
        ModuleListener<Sounds, PacketEvent.Receive<WorldEventS2CPacket>>
{
    public ListenerEffect(Sounds module)
    {
        super(module, PacketEvent.Receive.class, WorldEventS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<WorldEventS2CPacket> event)
    {
        WorldEventS2CPacket packet = event.getPacket();
        switch (packet.getEventId())
        {
            case 1038:
                if (module.portal.getValue())
                {
                    module.log("EndPortal: "
                            + packet.getPos().getX() + "-X, "
                            + packet.getPos().getY() + "-Y, "
                            + packet.getPos().getZ() + "-Z.");
                }

                break;
            case 1023:
                if (module.wither.getValue())
                {
                    if (module.coordLogger.getValue() == CoordLogger.Vanilla)
                    {
                        module.log("Wither: "
                            + packet.getPos().getX() + "-X, "
                            + packet.getPos().getY() + "-Y, "
                            + packet.getPos().getZ() + "-Z.");
                    }
                    else
                    {
                        double x = packet.getPos().getX() - mc.player.getX();
                        double z = packet.getPos().getZ() - mc.player.getZ();
                        double yaw = MathHelper.wrapDegrees(
                                Math.toDegrees(Math.atan2(x, z) - 90.0));

                        module.log("Wither: "
                            + mc.player.getX() + "-X, "
                            + mc.player.getZ() + "-Z, "
                            + yaw + "-Angle.");
                    }
                }

                break;
            case 1028:
                if (module.dragon.getValue())
                {
                    double x = packet.getPos().getX() - mc.player.getX();
                    double z = packet.getPos().getZ() - mc.player.getZ();
                    double yaw = MathHelper.wrapDegrees(
                            Math.toDegrees(Math.atan2(x, z) - 90.0));

                    module.log("Dragon: "
                        + mc.player.getX() + "-X, "
                        + mc.player.getZ() + "-Z, "
                        + yaw + "-Angle.");
                }

                break;
            default:
        }
    }

}
