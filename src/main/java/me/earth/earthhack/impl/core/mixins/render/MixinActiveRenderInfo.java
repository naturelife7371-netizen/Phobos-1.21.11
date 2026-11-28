package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.impl.core.ducks.render.IActiveRenderInfo;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.nointerp.NoInterp;
import me.earth.earthhack.impl.modules.render.viewclip.CameraClip;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 1.21.11 port of the old ActiveRenderInfo silent-position and camera-clip
 * redirects.
 *
 * <p>1.12 interpolated Entity.posX/Y/Z directly. 1.21.11 Camera.update
 * interpolates {@code Entity.lastX/Y/Z} with {@code Entity.getX/Y/Z()}, so the
 * three INVOKE instruction sites are the closest behaviour-preserving hook.
 * The old orientCamera distance stores are now a single
 * {@code Camera.clipToSpace(float)} call, so the two old ModifyVariables are
 * merged into the one 1.21.11 distance clamp.</p>
 */
@Mixin(Camera.class)
public abstract class MixinActiveRenderInfo implements IActiveRenderInfo
{
    private static final ModuleCache<NoInterp> NOINTERP =
        Caches.getModule(NoInterp.class);
    private static final ModuleCache<CameraClip> CAMERA_CLIP =
        Caches.getModule(CameraClip.class);

    private static final SettingCache<Boolean, BooleanSetting, CameraClip>
        EXTEND = Caches.getSetting(CameraClip.class,
                                   BooleanSetting.class,
                                   "Extend",
                                   false);

    private static final SettingCache<Double, NumberSetting<Double>, CameraClip>
        DISTANCE = Caches.getSetting(CameraClip.class,
                                     Setting.class,
                                     "Distance",
                                     10.0);

    // Names that already exist on Camera are shadowed instead of generated;
    // the legacy pitch/rotation names have no counterpart and stay accessors.
    @Override
    @Shadow
    public abstract Vec3d getCameraPos();

    @Override
    @Shadow
    public abstract Entity getFocusedEntity();

    @Override
    @Accessor("pitch")
    public abstract float getCameraPitch();

    @Override
    @Shadow
    public abstract float getCameraYaw();

    @Override
    @Accessor("rotation")
    public abstract Quaternionf getCameraRotation();

    @Override
    @Shadow
    public abstract boolean isThirdPerson();

    @Redirect(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getX()D"))
    private static double posXHook(Entity entity)
    {
        return NoInterp.noInterpX(NOINTERP.get(), entity);
    }

    @Redirect(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getY()D"))
    private static double posYHook(Entity entity)
    {
        return NoInterp.noInterpY(NOINTERP.get(), entity);
    }

    @Redirect(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getZ()D"))
    private static double posZHook(Entity entity)
    {
        return NoInterp.noInterpZ(NOINTERP.get(), entity);
    }

    @Redirect(
        method = "update",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/Camera;clipToSpace(F)F"))
    private float cameraClipHook(Camera camera, float requestedDistance)
    {
        if (!CAMERA_CLIP.isEnabled()) {
            return requestedDistance;
        }

        return EXTEND.getValue()
            ? DISTANCE.getValue().floatValue()
            : 4.0f;
    }
}
