package me.earth.earthhack.impl.core.mixins.entity.living.player;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.core.ducks.entity.IEntityOtherPlayerMP;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.nointerp.NoInterp;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11 port of the OtherClientPlayerEntity mixin.
 *
 * <p>attackEntityFrom/onLivingUpdate/setRotation became clientDamage/tick and
 * setYaw/setPitch. The old position packet method no longer carries interpolation
 * increments, so the current NoInterp increment state is reused.</p>
 */
@Mixin(OtherClientPlayerEntity.class)
public abstract class MixinEntityOtherPlayerMP extends MixinAbstractClientPlayer
        implements IEntityOtherPlayerMP
{
    private static final ModuleCache<NoInterp> NOINTERP =
            Caches.getModule(NoInterp.class);
    private static final ModuleCache<Spectate> SPECTATE =
            Caches.getModule(Spectate.class);

    private float theYaw;
    private float thePitch;

    @Override
    public boolean attackEntitySuper(DamageSource source, float amount)
    {
        return ((OtherClientPlayerEntity) (Object) this).clientDamage(source);
    }

    @Inject(method = "clientDamage", at = @At("HEAD"), cancellable = true)
    public void attackEntityFromHook(DamageSource source,
                                     CallbackInfoReturnable<Boolean> cir)
    {
        if (shouldAttackSuper())
        {
            cir.setReturnValue(returnFromSuperAttack(source, 0.0f));
        }
    }

    @Inject(
        method = "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V",
        at = @At("RETURN"))
    public void setPositionAndRotationDirectHook(Vec3d position,
                                                 float yaw,
                                                 float pitch,
                                                 CallbackInfo ci)
    {
        if (NOINTERP.isEnabled())
        {
            NoInterp.handleNoInterp(NOINTERP.get(),
                                    (Entity) (Object) this,
                                    getPosIncrements(),
                                    position.x,
                                    position.y,
                                    position.z,
                                    yaw,
                                    pitch);
        }
    }

    @Inject(
        method = "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V",
        at = @At("HEAD"))
    public void onLivingUpdateHead(Vec3d position,
                                   float yaw,
                                   float pitch,
                                   CallbackInfo ci)
    {
        theYaw = getYaw();
        thePitch = getPitch();
    }

    @ModifyVariable(
        method = "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V",
        at = @At("HEAD"),
        index = 2,
        argsOnly = true)
    public float setRotationHook(float yaw)
    {
        return shouldKeepRotation() ? theYaw : yaw;
    }

    @ModifyVariable(
        method = "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V",
        at = @At("HEAD"),
        index = 3,
        argsOnly = true)
    public float setPitchHook(float pitch)
    {
        return shouldKeepRotation() ? thePitch : pitch;
    }

    private boolean shouldKeepRotation()
    {
        return SPECTATE.isEnabled()
            && SPECTATE.returnIfPresent(Spectate::shouldTurn, false)
            && (Object) this == SPECTATE.returnIfPresent(
                Spectate::getRender, null);
    }
}
