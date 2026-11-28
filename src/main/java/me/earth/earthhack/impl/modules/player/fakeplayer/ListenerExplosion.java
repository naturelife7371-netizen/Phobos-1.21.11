package me.earth.earthhack.impl.modules.player.fakeplayer;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

final class ListenerExplosion extends
        ModuleListener<FakePlayer, PacketEvent.Receive<ExplosionS2CPacket>>
{
    public ListenerExplosion(FakePlayer module)
    {
        super(module, PacketEvent.Receive.class, ExplosionS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ExplosionS2CPacket> event)
    {
        if (module.damage.getValue())
        {
            mc.execute(() -> handleExplosion(event.getPacket()));
        }
    }

    private void handleExplosion(ExplosionS2CPacket packet)
    {
        if (mc.world == null
            || module.fakePlayer == null
            || !module.isEnabled())
        {
            return;
        }

        double x = packet.center().x;
        double y = packet.center().y;
        double z = packet.center().z;

        double distance = Math.sqrt(module.fakePlayer.squaredDistanceTo(x, y, z)) / 12.0;
        if (distance > 1.0)
        {
            return;
        }

        float size = packet.radius();
        double density = getBlockDensity(new Vec3d(x, y, z),
                module.fakePlayer.getBoundingBox());

        double densityDistance = distance = (1.0 - distance) * density;
        float damage = (float) ((densityDistance * densityDistance + distance)
                                    / 2.0 * 7.0 * size * 2.0f + 1.0);
        DamageSource damageSource = mc.world.getDamageSources()
                .explosion(mc.player, mc.player);

        float limbSwing = module.fakePlayer.handSwingProgress;
        module.fakePlayer.attackEntityFrom(damageSource, damage);
        module.fakePlayer.handSwingProgress = limbSwing;
    }

    /**
     * Yarn 1.21.11 removed World.getBlockDensity; this is the equivalent 8x8x8
     * ray sampling that the original method performed.
     */
    private double getBlockDensity(Vec3d target, Box box)
    {
        double density = 1.0;
        for (int i = 0; i < 8; i++)
        {
            for (int j = 0; j < 8; j++)
            {
                for (int k = 0; k < 8; k++)
                {
                    Vec3d end = new Vec3d(
                            box.minX + (box.maxX - box.minX) * (i / 7.0),
                            box.minY + (box.maxY - box.minY) * (j / 7.0),
                            box.minZ + (box.maxZ - box.minZ) * (k / 7.0));
                    BlockHitResult result = mc.world.raycast(
                            new RaycastContext(target, end,
                                    RaycastContext.ShapeType.COLLIDER,
                                    RaycastContext.FluidHandling.NONE,
                                    module.fakePlayer));
                    if (result == null || result.getType() == HitResult.Type.MISS)
                    {
                        density -= 1.0 / 512.0;
                    }
                }
            }
        }
        return density;
    }

}
