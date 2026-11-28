package me.earth.earthhack.impl.modules.combat.pistonaura;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.BlockPos;

final class ListenerExplosion extends
            ModuleListener<PistonAura, PacketEvent.Receive<ExplosionS2CPacket>>
{
    public ListenerExplosion(PistonAura module)
    {
        super(module, PacketEvent.Receive.class, ExplosionS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ExplosionS2CPacket> event)
    {
        if (!module.explosions.getValue())
        {
            return;
        }

        mc.execute(() ->
        {
            if (module.current != null)
            {
                ExplosionS2CPacket packet = event.getPacket();
                BlockPos pos =
                    BlockPos.ofFloored(packet.center().getX(), packet.center().getY(), packet.center().getZ());

                if (pos.equals(module.current.getStartPos().up())
                        || pos.equals(module.current.getCrystalPos().up()))
                {
                    module.current.setValid(false);
                    return;
                }

                BlockPos piston = module.current.getPistonPos();
                BlockPos redstone = module.current.getRedstonePos();
                double radius = packet.radius();
                if (isWithinBlast(piston, pos, radius)
                        || isWithinBlast(redstone, pos, radius))
                {
                    module.current.setValid(false);
                }
            }
        });
    }

    private static boolean isWithinBlast(BlockPos target, BlockPos center,
                                         double radius)
    {
        if (target == null)
        {
            return false;
        }
        double dx = target.getX() + 0.5 - center.getX();
        double dy = target.getY() + 0.5 - center.getY();
        double dz = target.getZ() + 0.5 - center.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz) <= radius;
    }

}
