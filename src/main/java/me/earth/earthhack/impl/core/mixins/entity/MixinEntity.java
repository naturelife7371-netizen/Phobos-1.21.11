package me.earth.earthhack.impl.core.mixins.entity;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntity;
import me.earth.earthhack.impl.core.ducks.entity.IEntityNoInterp;
import me.earth.earthhack.impl.event.events.misc.ReachEvent;
import me.earth.earthhack.impl.event.events.movement.MoveEvent;
import me.earth.earthhack.impl.event.events.movement.OnGroundEvent;
import me.earth.earthhack.impl.event.events.movement.StepEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import me.earth.earthhack.impl.modules.misc.nointerp.NoInterp;
import me.earth.earthhack.impl.modules.movement.autosprint.AutoSprint;
import me.earth.earthhack.impl.modules.movement.autosprint.mode.SprintMode;
import me.earth.earthhack.impl.modules.movement.step.Step;
import me.earth.earthhack.impl.modules.movement.velocity.Velocity;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.minecraft.entity.EntityType;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

/**
 * 1.21.11 port of the old Entity mixin.
 *
 * <p>Legacy mutable position/motion fields were replaced by final position
 * state plus {@link Vec3d} velocity. Injection points were moved to the
 * behaviourally equivalent 1.21.11 methods; exact substitutions are recorded
 * in PORT_MIXIN_RENDER_ENTITY.md.</p>
 */
@Mixin(Entity.class)
public abstract class MixinEntity implements IEntity, Globals
{
    private static final ModuleCache<NoRender> NO_RENDER =
        Caches.getModule(NoRender.class);
    private static final ModuleCache<AutoSprint> SPRINT =
        Caches.getModule(AutoSprint.class);
    private static final ModuleCache<Velocity> VELOCITY =
        Caches.getModule(Velocity.class);
    private static final ModuleCache<NoInterp> NOINTERP =
        Caches.getModule(NoInterp.class);
    private static final SettingCache<Boolean, BooleanSetting, Velocity>
        NO_PUSH = Caches.getSetting(
            Velocity.class, BooleanSetting.class, "NoPush", false);
    private static final SettingCache<Boolean, BooleanSetting, Step>
        STEP_COMP = Caches.getSetting(
            Step.class, BooleanSetting.class, "Compatibility", false);
    private static final SettingCache<Integer, NumberSetting<Integer>, Management>
        DEATH_TIME = Caches.getSetting(
            Management.class, Setting.class, "DeathTime", 500);

    @Shadow public double lastX;
    @Shadow public double lastY;
    @Shadow public double lastZ;
    @Shadow public double lastRenderX;
    @Shadow public double lastRenderY;
    @Shadow public double lastRenderZ;
    @Shadow public float lastYaw;
    @Shadow public float lastPitch;
    @Shadow public boolean noClip;
    @Shadow public boolean horizontalCollision;
    @Shadow public boolean verticalCollision;
    @Shadow public boolean groundCollision;

    @Shadow protected abstract boolean getFlag(int flag);
    @Shadow public abstract Box getBoundingBox();
    @Shadow public abstract boolean isSneaking();
    @Shadow public abstract World getEntityWorld();
    @Shadow public abstract Vec3d getVelocity();
    @Shadow public abstract float getStepHeight();
    @Shadow public abstract boolean isOnGround();
    @Shadow public abstract boolean isRemoved();
    @Shadow public abstract void setOnGround(boolean onGround);
    @Shadow public abstract void addVelocity(Vec3d velocity);
    @Shadow public abstract void setYaw(float yaw);
    @Shadow public abstract void setPitch(float pitch);
    @Shadow public abstract float getYaw();
    @Shadow public abstract float getPitch();

    @Unique private long oldServerX;
    @Unique private long oldServerY;
    @Unique private long oldServerZ;
    @Unique private final StopWatch pseudoWatch = new StopWatch();
    @Unique private MoveEvent moveEvent;
    @Unique private Float prevHeight;
    @Unique private Float stepHeightOverride;
    @Unique private Supplier<EntityType> type;
    @Unique private boolean pseudoDead;
    @Unique private long stamp;
    @Unique private boolean dummy;

    @Override
    public EntityType getType()
    {
        return type.get();
    }

    @Override
    public long getDeathTime()
    {
        // 1.21.11 no longer stores a death tick counter on Entity.
        return 0;
    }

    @Override
    public void setOldServerPos(long x, long y, long z)
    {
        oldServerX = x;
        oldServerY = y;
        oldServerZ = z;
    }

    @Override
    public long getOldServerPosX() { return oldServerX; }

    @Override
    public long getOldServerPosY() { return oldServerY; }

    @Override
    public long getOldServerPosZ() { return oldServerZ; }

    @Override
    public boolean isPseudoDead()
    {
        if (pseudoDead
            && !isRemoved()
            && pseudoWatch.passed(DEATH_TIME.getValue()))
        {
            pseudoDead = false;
        }
        return pseudoDead;
    }

    @Override
    public void setPseudoDead(boolean pseudoDead)
    {
        this.pseudoDead = pseudoDead;
        if (pseudoDead) {
            pseudoWatch.reset();
        }
    }

    @Override
    public StopWatch getPseudoTime()
    {
        return pseudoWatch;
    }

    @Override
    public long getTimeStamp()
    {
        return stamp;
    }

    @Override
    public boolean isDummy()
    {
        return dummy;
    }

    @Override
    public void setDummy(boolean dummy)
    {
        this.dummy = dummy;
    }

    @Override
    public void setStepHeight(float stepHeight)
    {
        this.stepHeightOverride = stepHeight;
    }

    @Override
    public void resetStepHeight()
    {
        this.stepHeightOverride = null;
    }

    /**
     * 1.12 Entity.isInWeb was a flag maintained by web collision. 1.21.11
     * derives it from the block at the entity position.
     */
    @Override
    public boolean inWeb()
    {
        return getEntityWorld()
            .getBlockState(((Entity) (Object) this).getBlockPos())
            .isOf(Blocks.COBWEB);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void ctrHook(CallbackInfo ci)
    {
        type = EntityType.getEntityType(Entity.class.cast(this));
        stamp = System.currentTimeMillis();
    }

    @Inject(method = "spawnSprintingParticles", at = @At("HEAD"), cancellable = true)
    private void createRunningParticlesHook(CallbackInfo ci)
    {
        if (isClientPlayer()
            && SPRINT.isEnabled()
            && SPRINT.returnIfPresent(AutoSprint::getMode, null) == SprintMode.Rage)
        {
            ci.cancel();
        }
    }

    @Inject(method = "move", at = @At("HEAD"), cancellable = true)
    private void moveEntityHookHead(MovementType type,
                                    Vec3d movement,
                                    CallbackInfo ci)
    {
        if (isClientPlayer())
        {
            moveEvent = new MoveEvent(type,
                                      movement.x,
                                      movement.y,
                                      movement.z,
                                      isSneaking());
            Bus.EVENT_BUS.post(moveEvent);
            if (moveEvent.isCancelled()) {
                ci.cancel();
            }
        }
    }

    @ModifyVariable(method = "move",
                    at = @At("HEAD"),
                    index = 2,
                    argsOnly = true)
    private Vec3d setMovement(Vec3d movement)
    {
        return moveEvent == null
            ? movement
            : new Vec3d(moveEvent.getX(), moveEvent.getY(), moveEvent.getZ());
    }

    @Inject(method = "getStepHeight", at = @At("RETURN"), cancellable = true)
    private void stepHeightHook(CallbackInfoReturnable<Float> cir)
    {
        if (stepHeightOverride != null)
        {
            cir.setReturnValue(stepHeightOverride);
        }

        if (isClientPlayer())
        {
            // Keep the original (vanilla) height for POST: the module raises
            // the return value, but the actual step must be compared against
            // the height we started with, as in the original client.
            float originalHeight = cir.getReturnValueF();
            StepEvent event = new StepEvent(Stage.PRE,
                                            getBoundingBox(),
                                            originalHeight);
            Bus.EVENT_BUS.post(event);
            prevHeight = originalHeight;
            cir.setReturnValue(event.getHeight());
        }
    }

    @Inject(
        method = "move",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/entity/Entity;" +
                          "adjustMovementForCollisions(Lnet/minecraft/util/math/Vec3d;" +
                          ")Lnet/minecraft/util/math/Vec3d;",
                 ordinal = 0,
                 shift = At.Shift.AFTER))
    private void stepPostHook(MovementType type,
                              Vec3d movement,
                              CallbackInfo ci)
    {
        if (isClientPlayer())
        {
            StepEvent event = new StepEvent(Stage.POST,
                                            getBoundingBox(),
                                            prevHeight != null ? prevHeight : 0.0f);
            Bus.EVENT_BUS.postReversed(event, null);
        }
    }

    @Inject(
        method = "move",
        at = @At(value = "INVOKE",
                 target = "Lnet/minecraft/entity/Entity;isOnGround()Z",
                 ordinal = 0,
                 shift = At.Shift.AFTER))
    private void onGroundHook(MovementType type,
                              Vec3d movement,
                              CallbackInfo ci)
    {
        if (isClientPlayer())
        {
            OnGroundEvent event = new OnGroundEvent();
            Bus.EVENT_BUS.post(event);
            setOnGround(isOnGround() || event.isCancelled());
        }
    }

    @Inject(
        method = "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V",
        at = @At("RETURN"))
    private void updateTrackedPositionAndAnglesHook(Vec3d position,
                                                    float yaw,
                                                    float pitch,
                                                    CallbackInfo ci)
    {
        if (this instanceof IEntityNoInterp)
        {
            IEntityNoInterp noInterp = (IEntityNoInterp) this;
            noInterp.setNoInterpX(position.x);
            noInterp.setNoInterpY(position.y);
            noInterp.setNoInterpZ(position.z);
        }
    }

    @Inject(method = "move", at = @At("RETURN"))
    private void moveEntityHookReturn(MovementType type,
                                      Vec3d movement,
                                      CallbackInfo ci)
    {
        moveEvent = null;
        if (isClientPlayer() && prevHeight != null)
        {
            prevHeight = null;
        }
    }

    @Inject(method = "getTargetingMargin",
            at = @At("RETURN"),
            cancellable = true)
    private void getCollisionBorderSizeHook(CallbackInfoReturnable<Float> cir)
    {
        ReachEvent event = new ReachEvent(0.0f, cir.getReturnValueF());
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled()) {
            cir.setReturnValue(event.getHitBox());
        }
    }

    /** Legacy addVelocity in applyEntityCollision is now pushAwayFrom. */
    @Redirect(method = "pushAwayFrom",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
    private void addVelocityHook(Entity entity, double x, double y, double z)
    {
        if (entity != null
            && (!VELOCITY.isEnabled()
                || !NO_PUSH.getValue()
                || !entity.equals(MinecraftClient.getInstance().player)))
        {
            entity.addVelocity(x, y, z);
        }
    }

    @Inject(method = "remove", at = @At("RETURN"))
    private void setDeadHook(Entity.RemovalReason reason, CallbackInfo ci)
    {
        if (NOINTERP.returnIfPresent(NoInterp::shouldFixDeathJitter, false))
        {
            removeInterpolation();
            MinecraftClient.getInstance().execute(this::removeInterpolation);
        }
    }

    @Inject(method = "doesRenderOnFire", at = @At("HEAD"), cancellable = true)
    private void canRenderOnFireHook(CallbackInfoReturnable<Boolean> cir)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noEntityFire, false)) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private boolean isClientPlayer()
    {
        return (Object) this instanceof ClientPlayerEntity;
    }

    @Unique
    private void removeInterpolation()
    {
        Entity self = (Entity) (Object) this;
        lastX = self.getX();
        lastY = self.getY();
        lastZ = self.getZ();
        lastRenderX = self.getX();
        lastRenderY = self.getY();
        lastRenderZ = self.getZ();
        lastYaw = self.getYaw();
        lastPitch = self.getPitch();
        if (this instanceof IEntityNoInterp)
        {
            IEntityNoInterp noInterp = (IEntityNoInterp) this;
            noInterp.setNoInterpX(self.getX());
            noInterp.setNoInterpY(self.getY());
            noInterp.setNoInterpZ(self.getZ());
        }
    }
}
