package me.earth.earthhack.impl.util.minecraft;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.player.spectate.EntityPlayerNoInterp;
import me.earth.earthhack.impl.modules.render.nametags.IEntityNoNametag;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MotionTracker extends EntityPlayerNoInterp
    implements Globals, IEntityNoNametag
{
    public double extraPosX;
    public double extraPosY;
    public double extraPosZ;

    public double lastExtraPosX;
    public double lastExtraPosY;
    public double lastExtraPosZ;

    /** Kept as public fields because the original entity had public motionX/Y/Z. */
    public double motionX;
    public double motionY;
    public double motionZ;

    public PlayerEntity tracked;
    public volatile boolean active;
    public boolean shrinkPush;
    public boolean gravity;
    public double gravityFactor = 1.0;
    public double yPlusFactor = 1.0;
    public double yMinusFactor = 1.0;
    public int ticks;

    public MotionTracker(ClientWorld worldIn, PlayerEntity from)
    {
        super(worldIn, new GameProfile(from.getGameProfile().id(),
                "Motion-Tracker-" + from.getGameProfile().name()));
        this.tracked = from;
        this.setId(from.getId() * -1);
        this.copyPositionAndRotation(from);
        this.syncMotion();
    }

    @SuppressWarnings("unused")
    private MotionTracker(ClientWorld worldIn) // to appease the minecraft development intellij plugin do not use >:(
    {
        super(worldIn, new GameProfile(UUID.randomUUID(), "Motion-Tracker"));
    }

    /** Compatibility with the original Entity.copyLocationAndAnglesFrom. */
    public void copyLocationAndAnglesFrom(Entity entity)
    {
        this.copyPositionAndRotation(entity);
    }

    private void syncMotion()
    {
        this.setVelocity(motionX, motionY, motionZ);
    }

    public void resetMotion()
    {
        this.motionX = 0.0;
        this.motionY = 0.0;
        this.motionZ = 0.0;
        this.syncMotion();
    }

    // TODO: this is kinda bad
    public void pushOutOfBlocks(PushMode mode)
    {
        Box axisalignedbb = shrinkPush
            ? this.getBoundingBox().expand(-0.0625, -0.0625, -0.0625)
            : this.getBoundingBox();

        // TODO: smarter way than calling this 4 times?????
        double offset = (double)this.getWidth() * 0.35D;
        mode.pushOutOfBlocks(this, this.getX() - offset,
                             axisalignedbb.minY + 0.5D, this.getZ() + offset);
        mode.pushOutOfBlocks(this, this.getX() - offset,
                             axisalignedbb.minY + 0.5D, this.getZ() - offset);
        mode.pushOutOfBlocks(this, this.getX() + offset,
                             axisalignedbb.minY + 0.5D, this.getZ() - offset);
        mode.pushOutOfBlocks(this, this.getX() + offset,
                             axisalignedbb.minY + 0.5D, this.getZ() + offset);
    }

    public void updateFromTrackedEntity()
    {
        Vec3d velocity = tracked.getVelocity();
        this.motionX = velocity.x;
        this.motionY = velocity.y > 0.0
                        ? velocity.y * yPlusFactor
                        : velocity.y * yMinusFactor;
        this.motionZ = velocity.z;

        if (gravity) {
            this.motionY -= 0.03999999910593033D * gravityFactor * ticks; // * 0.9800000190734863D ?
        }

        Box expanded = this.getBoundingBox().expand(
                motionX, motionY, motionZ);
        List<VoxelShape> list1 = new ArrayList<>();
        for (VoxelShape shape : this.getEntityWorld().getBlockCollisions(this,
                                                                   expanded)) {
            list1.add(shape);
        }
        if (this.motionY != 0.0D)
        {
            for (VoxelShape shape : list1)
            {
                this.motionY = shape.calculateMaxDistance(
                        Direction.Axis.Y, this.getBoundingBox(), this.motionY);
            }

            this.setBoundingBox(this.getBoundingBox().offset(
                    0.0D, this.motionY, 0.0D));
        }

        if (this.motionX != 0.0D)
        {
            for (VoxelShape shape : list1)
            {
                this.motionX = shape.calculateMaxDistance(
                        Direction.Axis.X, this.getBoundingBox(), this.motionX);
            }

            if (this.motionX != 0.0D)
            {
                this.setBoundingBox(this.getBoundingBox().offset(
                        this.motionX, 0.0D, 0.0D));
            }
        }

        if (motionY != 0.0D)
        {
            for (VoxelShape shape : list1)
            {
                this.motionZ = shape.calculateMaxDistance(
                        Direction.Axis.Z, this.getBoundingBox(), this.motionZ);
            }

            if (this.motionZ != 0.0D)
            {
                this.setBoundingBox(this.getBoundingBox().offset(
                        0.0D, 0.0D, this.motionZ));
            }
        }

        this.resetPositionToBB();
        this.setOnGround(tracked.isOnGround());
        this.lastX = tracked.lastX;
        this.lastY = tracked.lastY;
        this.lastZ = tracked.lastZ;
        this.horizontalCollision = tracked.horizontalCollision;
        this.verticalCollision = tracked.verticalCollision;
        this.forwardSpeed = tracked.forwardSpeed;
        this.sidewaysSpeed = tracked.sidewaysSpeed;
        this.upwardSpeed = tracked.upwardSpeed;
        this.lastRenderX = getX();
        this.lastRenderY = getY();
        this.lastRenderZ = getZ();
        this.lastExtraPosX = extraPosX;
        this.lastExtraPosY = extraPosY;
        this.lastExtraPosZ = extraPosZ;
        this.syncMotion();
    }

    private void resetPositionToBB()
    {
        Box box = this.getBoundingBox();
        this.setPos((box.minX + box.maxX) / 2.0D,
                    (box.minY + box.maxY) / 2.0D,
                    (box.minZ + box.maxZ) / 2.0D);
    }

    @Override
    public void tick()
    {
        // NOP
    }

    @Override
    public void tickMovement()
    {
        // NOP
    }

    /** Original setDead(): mark this tracker as removed. */
    public void setDead()
    {
        this.remove(Entity.RemovalReason.DISCARDED);
    }

    @Override
    public boolean isSpectator()
    {
        return false;
    }

    @Override
    public boolean isInCreativeMode()
    {
        return false;
    }

}
