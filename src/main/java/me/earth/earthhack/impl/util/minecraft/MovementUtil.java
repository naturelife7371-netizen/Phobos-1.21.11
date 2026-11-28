package me.earth.earthhack.impl.util.minecraft;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.movement.MoveEvent;
import net.minecraft.client.input.Input;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

import java.util.Objects;

public class MovementUtil implements Globals
{
    public static boolean isMoving()
    {
        return mc.player.forwardSpeed != 0.0 || mc.player.sidewaysSpeed != 0.0;
    }

    public static boolean anyMovementKeys()
    {
        PlayerInput input = input();
        return input.forward()
                || input.backward()
                || input.left()
                || input.right()
                || input.jump()
                || input.sneak();
    }

    public static boolean noMovementKeys()
    {
        PlayerInput input = input();
        return !input.forward()
                && !input.backward()
                && !input.right()
                && !input.left();
    }

    public static boolean noMovementKeysOrJump()
    {
        return noMovementKeys() && !mc.options.jumpKey.isPressed();
    }

    private static PlayerInput input()
    {
        Input input = mc.player.input;
        return input != null ? input.playerInput : mc.player.getLastPlayerInput();
    }

    public static void setMoveSpeed(double speed) {
        Vec2f movement = mc.player.input.getMovementInput();
        double forward = movement.y;
        double strafe = movement.x;
        float yaw = mc.player.getYaw();
        if (forward == 0.0 && strafe == 0.0) {
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(0.0, velocity.y, 0.0);
        } else {
            if (forward != 0.0) {
                if (strafe > 0.0) {
                    yaw += ((forward > 0.0) ? -45 : 45);
                } else if (strafe < 0.0) {
                    yaw += ((forward > 0.0) ? 45 : -45);
                }
                strafe = 0.0;
                if (forward > 0.0) {
                    forward = 1.0;
                } else if (forward < 0.0) {
                    forward = -1.0;
                }
            }
            Vec3d velocity = mc.player.getVelocity();
            mc.player.setVelocity(
                forward * speed * -Math.sin(Math.toRadians(yaw))
                    + strafe * speed * Math.cos(Math.toRadians(yaw)),
                velocity.y,
                forward * speed * Math.cos(Math.toRadians(yaw))
                    - strafe * speed * -Math.sin(Math.toRadians(yaw)));
        }
    }


    public static void strafe(MoveEvent event, double speed)
    {
        if (isMoving())
        {
            double[] strafe = strafe(speed);
            event.setX(strafe[0]);
            event.setZ(strafe[1]);
        }
        else
        {
            event.setX(0.0);
            event.setZ(0.0);
        }
    }

    public static double[] strafe(double speed)
    {
        return strafe(mc.player, speed);
    }

    public static double[] strafe(Entity entity, double speed)
    {
        return strafe(entity, getInput(), speed);
    }

    private static MovementInput getInput()
    {
        Vec2f movement = mc.player.input.getMovementInput();
        MovementInput input = new MovementInput();
        input.moveForward = movement.y;
        input.moveStrafe = movement.x;
        PlayerInput playerInput = input();
        input.forwardKeyDown = playerInput.forward();
        input.backKeyDown = playerInput.backward();
        input.leftKeyDown = playerInput.left();
        input.rightKeyDown = playerInput.right();
        input.jump = playerInput.jump();
        input.sneak = playerInput.sneak();
        input.sprint = playerInput.sprint();
        return input;
    }

    public static double[] strafe(Entity entity,
                                  MovementInput movementInput,
                                  double speed)
    {
        float moveForward = movementInput.moveForward;
        float moveStrafe  = movementInput.moveStrafe;
        float rotationYaw = entity.getYaw(
                mc.getRenderTickCounter().getTickProgress(true));

        if (moveForward != 0.0f)
        {
            if (moveStrafe > 0.0f)
            {
                rotationYaw += ((moveForward > 0.0f) ? -45 : 45);
            }
            else if (moveStrafe < 0.0f)
            {
                rotationYaw += ((moveForward > 0.0f) ? 45 : -45);
            }
            moveStrafe = 0.0f;
            if (moveForward > 0.0f)
            {
                moveForward = 1.0f;
            }
            else if (moveForward < 0.0f)
            {
                moveForward = -1.0f;
            }
        }

        double posX =
                moveForward * speed * -Math.sin(Math.toRadians(rotationYaw))
                + moveStrafe * speed * Math.cos(Math.toRadians(rotationYaw));
        double posZ =
                moveForward * speed * Math.cos(Math.toRadians(rotationYaw))
                - moveStrafe * speed * -Math.sin(Math.toRadians(rotationYaw));

        return new double[] {posX, posZ};
    }

    public static MovementInput inverse(Entity entity, double speed)
    {
        MovementInput input = new MovementInput();
        input.sneak = entity.isSneaking();

        Vec3d velocity = entity.getVelocity();
        for (float d = -1.0f; d <= 1.0f; d += 1.0f)
        {
            for (float e = -1.0f; e <= 1.0f; e += 1.0f)
            {
                MovementInput dummyInput = new MovementInput();
                dummyInput.moveForward = d;
                dummyInput.moveStrafe = e;
                dummyInput.sneak = entity.isSneaking();
                double[] moveVec = strafe(entity, dummyInput, speed);
                if (entity.isSneaking())
                {
                    moveVec[0] *= 0.3f;
                    moveVec[1] *= 0.3f;
                }

                double targetMotionX = moveVec[0];
                double targetMotionZ = moveVec[1];
                if ((targetMotionX < 0 ? velocity.x <= targetMotionX : velocity.x >= targetMotionX)
                    && (targetMotionZ < 0 ? velocity.z <= targetMotionZ : velocity.z >= targetMotionZ))
                {
                    input.moveForward = d;
                    input.moveStrafe = e;
                    break;
                }
            }
        }

        return input;
    }

    public static double getDistance2D()
    {
        double xDist = mc.player.getX() - mc.player.lastX;
        double zDist = mc.player.getZ() - mc.player.lastZ;
        return Math.sqrt(xDist * xDist + zDist * zDist);
    }

    public static double getDistance3D()
    {
        double xDist = mc.player.getX() - mc.player.lastX;
        double yDist = mc.player.getY() - mc.player.lastY;
        double zDist = mc.player.getZ() - mc.player.lastZ;
        return Math.sqrt(xDist * xDist + yDist * yDist + zDist * zDist);
    }

    // TODO: Slowness?
    public static double getSpeed()
    {
        return getSpeed(false);
    }

    public static double getSpeed(boolean slowness, double defaultSpeed)
    {

        if (mc.player.hasStatusEffect(StatusEffects.SPEED))
        {
            int amplifier = Objects.requireNonNull(
                    mc.player.getStatusEffect(StatusEffects.SPEED))
                    .getAmplifier();

            defaultSpeed *= 1.0 + 0.2 * (amplifier + 1);
        }

        if (slowness && mc.player.hasStatusEffect(StatusEffects.SLOWNESS))
        {
            int amplifier = Objects.requireNonNull(
                    mc.player.getStatusEffect(StatusEffects.SLOWNESS))
                    .getAmplifier();

            defaultSpeed /= 1.0 + 0.2 * (amplifier + 1);
        }

        return defaultSpeed;
    }

    public static double getSpeed(boolean slowness)
    {
        double defaultSpeed = 0.2873;

        if (mc.player.hasStatusEffect(StatusEffects.SPEED))
        {
            int amplifier = Objects.requireNonNull(
                    mc.player.getStatusEffect(StatusEffects.SPEED))
                    .getAmplifier();

            defaultSpeed *= 1.0 + 0.2 * (amplifier + 1);
        }

        if (slowness && mc.player.hasStatusEffect(StatusEffects.SLOWNESS))
        {
            int amplifier = Objects.requireNonNull(
                    mc.player.getStatusEffect(StatusEffects.SLOWNESS))
                             .getAmplifier();

            defaultSpeed /= 1.0 + 0.2 * (amplifier + 1);
        }

        return defaultSpeed;
    }

    public static double getJumpSpeed()
    {
        double defaultSpeed = 0.0;

        if (mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST))
        {
            //noinspection ConstantConditions
            int amplifier = mc.player.getStatusEffect(StatusEffects.JUMP_BOOST).getAmplifier();
            defaultSpeed += (amplifier + 1) * 0.1;
        }

        return defaultSpeed;
    }

    public static boolean isInMovementDirection(double x, double y, double z)
    {
        Vec3d velocity = mc.player.getVelocity();
        if (velocity.x != 0.0 || velocity.z != 0.0)
        {
            BlockPos movingPos = BlockPos.ofFloored(mc.player.getEntityPos())
                    .add((int)(velocity.x * 10000), 0, (int)(velocity.z * 10000));

            BlockPos antiPos   = BlockPos.ofFloored(mc.player.getEntityPos())
                    .add((int)(velocity.x * -10000), 0, (int)(velocity.y * -10000));

            return movingPos.getSquaredDistance(x, y, z)
                    < antiPos.getSquaredDistance(x, y, z);
        }

        return true;
    }

}
