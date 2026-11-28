package me.earth.earthhack.impl.core.ducks.render.entity;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/**
 * 1.21.11 accessor surface for {@link GameRenderer}.
 *
 * <p>Only accessors that map to real 1.21.11 fields/methods are exposed here.
 * The old rendererUpdateCount/rainXCoords/rainYCoords/debugView and
 * fovModifierHand fields no longer exist in GameRenderer; see
 * PORT_MIXIN_RENDER_ENTITY.md for the exact blockers and call sites.</p>
 */
public interface IEntityRenderer
{
    MinecraftClient getClient();

    Camera getCamera();

    float getViewDistanceBlocks();

    float getFovMultiplier();

    float getLastFovMultiplier();

    float getSkyDarknessValue();

    float getLastSkyDarknessValue();

    boolean isBlockOutlineEnabled();

    float invokeGetFov(Camera camera, float tickDelta, boolean useFovSetting);

    float getFarPlaneDistance();

    void invokeUpdateCameraState(float tickProgress);

    void invokeTiltViewWhenHurt(MatrixStack matrices, float tickProgress);

    void invokeRenderHand(float tickDelta, boolean touchscreen,
                          Matrix4f projectionMatrix);

    void invokeSetBlockOutlineEnabled(boolean enabled);
}
