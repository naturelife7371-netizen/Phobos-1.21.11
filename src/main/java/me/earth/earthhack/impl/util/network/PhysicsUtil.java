package me.earth.earthhack.impl.util.network;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayerSP;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LimbAnimator;
import net.minecraft.entity.LivingEntity;

import java.lang.reflect.Field;

public class PhysicsUtil implements Globals
{
    /**
     * Runs one movement tick without applying the visual side effects of that
     * tick to the real client player. The original 1.12.2 implementation saved
     * every animation field around {@code super.onUpdate()} and
     * {@code updateWalkingPlayer()}; 1.21.11 split those fields across Entity,
     * LivingEntity, ClientPlayerEntity and LimbAnimator, so each legacy field
     * is mapped to its modern counterpart below.
     */
    public static void runPhysicsTick()
    {
        ClientPlayerEntity player = mc.player;

        int handSwingTicks    = player.handSwingTicks;
        int itemUseTimeLeft   = getInt(player, LivingEntity.class,
                                       "itemUseTimeLeft");
        int hurtTime          = player.hurtTime;
        float lastHandSwing   = player.lastHandSwingProgress;
        float handSwing       = player.handSwingProgress;
        boolean handSwinging  = player.handSwinging;
        float yaw             = player.getYaw();
        float lastYaw         = player.lastYaw;
        float bodyYaw         = player.bodyYaw;
        float lastBodyYaw     = player.lastBodyYaw;
        float headYaw         = player.headYaw;
        float lastHeadYaw     = player.lastHeadYaw;
        float renderYaw       = player.renderYaw;
        float lastRenderYaw   = player.lastRenderYaw;
        float renderPitch     = player.renderPitch;
        float lastRenderPitch = player.lastRenderPitch;
        float distanceTraveled = player.distanceTraveled;
        double lastRenderX    = player.lastRenderX;
        double lastRenderY    = player.lastRenderY;
        double lastRenderZ    = player.lastRenderZ;

        LimbAnimator animator = player.limbAnimator;
        float lastSpeed       = getFloat(animator, "lastSpeed");
        float speed           = animator.getSpeed();
        float animationProgress = getFloat(animator, "animationProgress");
        float timeScale       = getFloat(animator, "timeScale");

        ((IEntityPlayerSP) player).superUpdate();

        player.handSwingTicks = handSwingTicks;
        setInt(player, LivingEntity.class, "itemUseTimeLeft", itemUseTimeLeft);
        player.hurtTime               = hurtTime;
        player.lastHandSwingProgress  = lastHandSwing;
        player.handSwingProgress      = handSwing;
        player.handSwinging           = handSwinging;
        player.setYaw(yaw);
        player.lastYaw                = lastYaw;
        player.bodyYaw                = bodyYaw;
        player.lastBodyYaw            = lastBodyYaw;
        player.headYaw                = headYaw;
        player.lastHeadYaw            = lastHeadYaw;
        player.renderYaw              = renderYaw;
        player.lastRenderYaw          = lastRenderYaw;
        player.renderPitch            = renderPitch;
        player.lastRenderPitch        = lastRenderPitch;
        player.distanceTraveled       = distanceTraveled;
        player.lastRenderX            = lastRenderX;
        player.lastRenderY            = lastRenderY;
        player.lastRenderZ            = lastRenderZ;

        setFloat(animator, "lastSpeed", lastSpeed);
        animator.setSpeed(speed);
        setFloat(animator, "animationProgress", animationProgress);
        setFloat(animator, "timeScale", timeScale);

        ((IEntityPlayerSP) player).invokeUpdateWalkingPlayer();
    }

    private static int getInt(Object target, Class<?> owner, String name)
    {
        try
        {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field.getInt(target);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(
                    "Failed to read " + owner.getName() + "." + name, e);
        }
    }

    private static void setInt(Object target, Class<?> owner, String name,
                               int value)
    {
        try
        {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.setInt(target, value);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(
                    "Failed to write " + owner.getName() + "." + name, e);
        }
    }

    private static float getFloat(Object target, String name)
    {
        try
        {
            Field field = LimbAnimator.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.getFloat(target);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(
                    "Failed to read LimbAnimator." + name, e);
        }
    }

    private static void setFloat(Object target, String name, float value)
    {
        try
        {
            Field field = LimbAnimator.class.getDeclaredField(name);
            field.setAccessible(true);
            field.setFloat(target, value);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(
                    "Failed to write LimbAnimator." + name, e);
        }
    }

}
