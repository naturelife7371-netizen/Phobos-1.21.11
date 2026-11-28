package me.earth.earthhack.impl.core.ducks.render;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

/**
 * 1.21.11 accessor surface for {@link Camera}.
 *
 * <p>The old ActiveRenderInfo exposed MODELVIEW/PROJECTION {@link java.nio.FloatBuffer}s.
 * Camera has no such fields; matrices are computed from position/rotation and
 * the projection matrix lives on GameRenderer.  The FloatBuffer accessors were
 * therefore removed instead of returning fake buffers.  Consumers must use
 * {@code context.matrices()} / {@code context.gameRenderer()} from the Fabric
 * world-render context.</p>
 */
public interface IActiveRenderInfo
{
    Vec3d getCameraPos();

    Entity getFocusedEntity();

    float getCameraPitch();

    float getCameraYaw();

    Quaternionf getCameraRotation();

    boolean isThirdPerson();
}
