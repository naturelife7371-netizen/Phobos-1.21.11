package me.earth.earthhack.impl.modules.player.fakeplayer.util;

import net.minecraft.entity.player.PlayerEntity;

public class Position
{
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final float head;
    private final double motionX;
    private final double motionY;
    private final double motionZ;

    public Position(PlayerEntity player)
    {
        this.x       = player.getX();
        this.y       = player.getY();
        this.z       = player.getZ();
        this.yaw     = player.getYaw();
        this.pitch   = player.getPitch();
        this.head    = player.getHeadYaw();
        this.motionX = player.getVelocity().x;
        this.motionY = player.getVelocity().y;
        this.motionZ = player.getVelocity().z;
    }

    public double getX()
    {
        return x;
    }

    public double getY()
    {
        return y;
    }

    public double getZ()
    {
        return z;
    }

    public float getYaw()
    {
        return yaw;
    }

    public float getPitch()
    {
        return pitch;
    }

    public float getHead()
    {
        return head;
    }

    public double getMotionX()
    {
        return motionX;
    }

    public double getMotionY()
    {
        return motionY;
    }

    public double getMotionZ()
    {
        return motionZ;
    }

}