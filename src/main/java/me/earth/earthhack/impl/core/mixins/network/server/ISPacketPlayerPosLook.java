package me.earth.earthhack.impl.core.mixins.network.server;

import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Position and rotation now live in the {@link EntityPosition} record
 * component {@code change}; relative flags moved to {@code relatives}.
 */
@Mixin(PlayerPositionLookS2CPacket.class)
public abstract class ISPacketPlayerPosLook
{
    @Accessor("teleportId")
    public abstract int getTeleportId();

    @Accessor("change")
    public abstract EntityPosition accessChange();

    @Accessor("change")
    public abstract void accessChange(EntityPosition change);

    public double getX()
    {
        return accessChange().position().x;
    }

    public double getY()
    {
        return accessChange().position().y;
    }

    public double getZ()
    {
        return accessChange().position().z;
    }

    public void setYaw(float yaw)
    {
        EntityPosition change = accessChange();
        accessChange(new EntityPosition(
            change.position(), change.deltaMovement(), yaw, change.pitch()));
    }

    public void setPitch(float pitch)
    {
        EntityPosition change = accessChange();
        accessChange(new EntityPosition(
            change.position(), change.deltaMovement(), change.yaw(), pitch));
    }
}
