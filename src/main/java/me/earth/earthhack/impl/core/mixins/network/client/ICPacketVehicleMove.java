package me.earth.earthhack.impl.core.mixins.network.client;

import net.minecraft.network.packet.c2s.play.VehicleMoveC2SPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VehicleMoveC2SPacket.class)
public abstract class ICPacketVehicleMove
{
    @Accessor("position")
    public abstract Vec3d accessPosition();

    @Accessor("position")
    public abstract void accessPosition(Vec3d position);

    public void setX(double x)
    {
        Vec3d position = accessPosition();
        accessPosition(new Vec3d(x, position.y, position.z));
    }

    public void setY(double y)
    {
        Vec3d position = accessPosition();
        accessPosition(new Vec3d(position.x, y, position.z));
    }

    public void setZ(double z)
    {
        Vec3d position = accessPosition();
        accessPosition(new Vec3d(position.x, position.y, z));
    }
}
