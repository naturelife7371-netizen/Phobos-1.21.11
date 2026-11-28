package me.earth.earthhack.impl.core.mixins.network.server;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The three legacy short motion fields now live in one {@link Vec3d}. Values
 * are converted with the old 8000-units-per-block scaling so the duck contract
 * keeps its integer type.
 */
@Mixin(EntityVelocityUpdateS2CPacket.class)
public abstract class ISPacketEntityVelocity
{
    private static final double SCALE = 8000.0;

    @Accessor("entityId")
    public abstract int getEntityID();

    @Accessor("velocity")
    public abstract Vec3d accessVelocity();

    @Accessor("velocity")
    public abstract void accessVelocity(Vec3d velocity);

    public int getX()
    {
        return (int) (accessVelocity().x * SCALE);
    }

    public void setX(int motionX)
    {
        Vec3d velocity = accessVelocity();
        accessVelocity(new Vec3d(motionX / SCALE, velocity.y, velocity.z));
    }

    public int getY()
    {
        return (int) (accessVelocity().y * SCALE);
    }

    public void setY(int motionY)
    {
        Vec3d velocity = accessVelocity();
        accessVelocity(new Vec3d(velocity.x, motionY / SCALE, velocity.z));
    }

    public int getZ()
    {
        return (int) (accessVelocity().z * SCALE);
    }

    public void setZ(int motionZ)
    {
        Vec3d velocity = accessVelocity();
        accessVelocity(new Vec3d(velocity.x, velocity.y, motionZ / SCALE));
    }
}
