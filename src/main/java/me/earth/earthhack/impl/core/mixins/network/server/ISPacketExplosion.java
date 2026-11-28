package me.earth.earthhack.impl.core.mixins.network.server;

import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

/**
 * Explosion knockback is now an {@code Optional<Vec3d>} instead of three
 * separate floats. Empty knockback reads as zero; a setter creates the vector
 * when it was absent and preserves the other two axes otherwise.
 */
@Mixin(ExplosionS2CPacket.class)
public abstract class ISPacketExplosion
{
    @Accessor("playerKnockback")
    public abstract Optional<Vec3d> accessPlayerKnockback();

    @Accessor("playerKnockback")
    public abstract void accessPlayerKnockback(Optional<Vec3d> knockback);

    public void setX(float x)
    {
        Vec3d knockback = accessPlayerKnockback().orElse(Vec3d.ZERO);
        accessPlayerKnockback(Optional.of(
            new Vec3d(x, knockback.y, knockback.z)));
    }

    public void setY(float y)
    {
        Vec3d knockback = accessPlayerKnockback().orElse(Vec3d.ZERO);
        accessPlayerKnockback(Optional.of(
            new Vec3d(knockback.x, y, knockback.z)));
    }

    public void setZ(float z)
    {
        Vec3d knockback = accessPlayerKnockback().orElse(Vec3d.ZERO);
        accessPlayerKnockback(Optional.of(
            new Vec3d(knockback.x, knockback.y, z)));
    }

    public float getX()
    {
        return (float) accessPlayerKnockback().orElse(Vec3d.ZERO).x;
    }

    public float getY()
    {
        return (float) accessPlayerKnockback().orElse(Vec3d.ZERO).y;
    }

    public float getZ()
    {
        return (float) accessPlayerKnockback().orElse(Vec3d.ZERO).z;
    }
}
