package me.earth.earthhack.impl.core.mixins.entity.living.player;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayerSP;
import me.earth.earthhack.impl.event.events.misc.UpdateEvent;
import me.earth.earthhack.impl.event.events.movement.BlockPushEvent;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.events.network.PreMotionUpdateEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.rotationbypass.Compatibility;
import me.earth.earthhack.impl.modules.misc.portals.Portals;
import me.earth.earthhack.impl.modules.movement.autosprint.AutoSprint;
import me.earth.earthhack.impl.modules.movement.autosprint.mode.SprintMode;
import me.earth.earthhack.impl.modules.movement.elytraflight.ElytraFlight;
import me.earth.earthhack.impl.modules.movement.elytraflight.mode.ElytraMode;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11 port of the old ClientPlayerEntity mixin.
 *
 * <p>onUpdate/onUpdateWalkingPlayer were replaced by tick and the private
 * sendMovementPackets method. Legacy posX/rotationYaw/onGround field reads
 * became Entity.getX/getYaw/isOnGround reads, and the GuiScreen pause redirect
 * no longer has a surviving target (see PORT_MIXIN_RENDER_ENTITY.md).</p>
 */
@Mixin(ClientPlayerEntity.class)
public abstract class MixinEntityPlayerSP extends MixinAbstractClientPlayer
        implements IEntityPlayerSP
{
    private static final ModuleCache<Spectate> SPECTATE =
        Caches.getModule(Spectate.class);
    private static final ModuleCache<ElytraFlight> ELYTRA_FLIGHT =
        Caches.getModule(ElytraFlight.class);
    private static final ModuleCache<AutoSprint> SPRINT =
        Caches.getModule(AutoSprint.class);
    private static final ModuleCache<Portals> PORTALS =
        Caches.getModule(Portals.class);
    private static final SettingCache<Boolean, BooleanSetting, Portals> CHAT =
        Caches.getSetting(Portals.class, BooleanSetting.class, "Chat", true);
    private static final ModuleCache<Compatibility> ROTATION_BYPASS =
        Caches.getModule(Compatibility.class);

    @Shadow public net.minecraft.client.input.Input input;
    @Shadow @Final public ClientPlayNetworkHandler networkHandler;

    private MotionUpdateEvent.Riding riding;
    private MotionUpdateEvent motionEvent = new MotionUpdateEvent();

    @Override @Accessor("lastXClient")
    public abstract double getLastReportedX();
    @Override @Accessor("lastYClient")
    public abstract double getLastReportedY();
    @Override @Accessor("lastZClient")
    public abstract double getLastReportedZ();
    @Override @Accessor("lastYawClient")
    public abstract float getLastReportedYaw();
    @Override @Accessor("lastPitchClient")
    public abstract float getLastReportedPitch();
    @Override @Accessor("lastOnGround")
    public abstract boolean getLastOnGround();
    @Override @Accessor("lastXClient")
    public abstract void setLastReportedX(double x);
    @Override @Accessor("lastYClient")
    public abstract void setLastReportedY(double y);
    @Override @Accessor("lastZClient")
    public abstract void setLastReportedZ(double z);
    @Override @Accessor("lastYawClient")
    public abstract void setLastReportedYaw(float yaw);
    @Override @Accessor("lastPitchClient")
    public abstract void setLastReportedPitch(float pitch);
    @Override @Accessor("ticksSinceLastPositionPacketSent")
    public abstract int getPositionUpdateTicks();
    @Override @Accessor("mountJumpStrength")
    public abstract void setHorseJumpPower(float jumpPower);

    @Override
    public void superUpdate()
    {
        super.tick();
    }

    @Override
    public void invokeUpdateWalkingPlayer()
    {
        invokeSendMovementPackets();
    }

    @Override
    public boolean isNoInterping()
    {
        return false;
    }

    private MotionUpdateEvent newMotionEvent()
    {
        Entity self = (Entity) (Object) this;
        return new MotionUpdateEvent(Stage.PRE,
                                     self.getX(),
                                     self.getY(),
                                     self.getZ(),
                                     self.getYaw(),
                                     self.getPitch(),
                                     self.isOnGround());
    }

    private boolean shouldApplyRotationBypass()
    {
        return ROTATION_BYPASS.isEnabled()
            && !ROTATION_BYPASS.returnIfPresent(
                Compatibility::isShowingRotations, false)
            && !PingBypass.isConnected();
    }

    /** Legacy closeScreenAndDropStack/XCarry hook has no 1.21.11 equivalent. */

    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V",
            shift = At.Shift.BEFORE))
    public void onUpdateHook(CallbackInfo info)
    {
        Bus.EVENT_BUS.post(new UpdateEvent());
    }

    @Inject(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;sendMovementPackets()V",
            shift = At.Shift.BEFORE))
    public void onUpdateWalkingPlayerPre(CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new PreMotionUpdateEvent());
        if (ROTATION_BYPASS.isEnabled())
        {
            motionEvent = newMotionEvent();
            if (!PingBypass.isConnected())
            {
                Bus.EVENT_BUS.post(motionEvent);
                if (motionEvent.isModified())
                {
                    float[] fixed = RotationUtil.fixRotation(
                            new float[]{motionEvent.getYaw(), motionEvent.getPitch()},
                            new float[]{Managers.ROTATION.getServerYaw(), Managers.ROTATION.getServerPitch()});
                    motionEvent.setYaw(fixed[0]);
                    motionEvent.setPitch(fixed[1]);
                }
                Entity self = (Entity) (Object) this;
                self.setPosition(motionEvent.getX(),
                                 motionEvent.getY(),
                                 motionEvent.getZ());
                self.setYaw(motionEvent.getRotationYaw());
                self.setPitch(motionEvent.getRotationPitch());
                self.setOnGround(motionEvent.isOnGround());
            }
        }
    }

    @Inject(
        method = "sendMovementPackets",
        at = @At("HEAD"),
        cancellable = true)
    public void ridingHook_1(CallbackInfo info)
    {
        Entity self = (Entity) (Object) this;
        riding = new MotionUpdateEvent.Riding(
            Stage.PRE,
            self.getX(),
            self.getY(),
            self.getZ(),
            self.getYaw(),
            self.getPitch(),
            self.isOnGround(),
            ((LivingEntity) (Object) this).sidewaysSpeed,
            ((LivingEntity) (Object) this).forwardSpeed,
            input.playerInput.jump(),
            input.playerInput.sneak());

        if (!PingBypass.isConnected())
        {
            Bus.EVENT_BUS.post(riding);
        }

        if (riding.isCancelled())
        {
            info.cancel();
            return;
        }

        if (!ROTATION_BYPASS.isEnabled())
        {
            motionEvent = newMotionEvent();
            if (!PingBypass.isConnected())
            {
                Bus.EVENT_BUS.post(motionEvent);
                if (motionEvent.isModified())
                {
                    float[] fixed = RotationUtil.fixRotation(
                            new float[]{motionEvent.getYaw(), motionEvent.getPitch()},
                            new float[]{Managers.ROTATION.getServerYaw(), Managers.ROTATION.getServerPitch()});
                    motionEvent.setYaw(fixed[0]);
                    motionEvent.setPitch(fixed[1]);
                }
            }
        }

        if (motionEvent.isCancelled())
        {
            info.cancel();
        }
    }

    @Inject(
        method = "sendMovementPackets",
        at = @At("RETURN"))
    public void onUpdateWalkingPlayer_Return(CallbackInfo info)
    {
        if (!PingBypass.isConnected())
        {
            Bus.EVENT_BUS.post(
                new MotionUpdateEvent.Riding(Stage.POST, riding));
            MotionUpdateEvent event =
                new MotionUpdateEvent(Stage.POST, motionEvent);
            event.setCancelled(motionEvent.isCancelled());
            Bus.EVENT_BUS.postReversed(event, null);
        }

        if (shouldApplyRotationBypass())
        {
            Entity self = (Entity) (Object) this;
            if (self.getX() == motionEvent.getX())
            {
                self.setPosition(motionEvent.getInitialX(),
                                 self.getY(),
                                 self.getZ());
            }
            if (self.getY() == motionEvent.getY())
            {
                self.setPosition(self.getX(),
                                 motionEvent.getInitialY(),
                                 self.getZ());
            }
            if (self.getZ() == motionEvent.getZ())
            {
                self.setPosition(self.getX(),
                                 self.getY(),
                                 motionEvent.getInitialZ());
            }
            if (self.getYaw() == motionEvent.getRotationYaw())
            {
                self.setYaw(motionEvent.getInitialYaw());
            }
            if (self.getPitch() == motionEvent.getRotationPitch())
            {
                self.setPitch(motionEvent.getInitialPitch());
            }
            if (self.isOnGround() == motionEvent.isOnGround())
            {
                self.setOnGround(motionEvent.isInitialOnGround());
            }
        }
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getEntityPos()Lnet/minecraft/util/math/Vec3d;"))
    public Vec3d posHook(Entity entity)
    {
        return new Vec3d(motionEvent.getX(),
                         motionEvent.getY(),
                         motionEvent.getZ());
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getX()D"))
    public double posXHook(Entity entity)
    {
        return motionEvent.getX();
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getY()D"))
    public double minYHook(Entity entity)
    {
        return motionEvent.getY();
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getZ()D"))
    public double posZHook(Entity entity)
    {
        return motionEvent.getZ();
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getYaw()F"))
    public float rotationYawHook(Entity entity)
    {
        return motionEvent.getYaw();
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;getPitch()F"))
    public float rotationPitchHook(Entity entity)
    {
        return motionEvent.getPitch();
    }

    @Redirect(
        method = "sendMovementPackets",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;isOnGround()Z"))
    public boolean onGroundHook(Entity entity)
    {
        return motionEvent.isOnGround();
    }

    @Inject(
        method = "canStartSprinting",
        at = @At("HEAD"),
        cancellable = true)
    public void setSprintingHook(CallbackInfoReturnable<Boolean> cir)
    {
        if (SPRINT.isEnabled()
                && AutoSprint.canSprintBetter()
                && SPRINT.returnIfPresent(
                    s -> s.getMode() == SprintMode.Rage, false)
                && MovementUtil.isMoving())
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(
        method = "pushOutOfBlocks(DD)V",
        at = @At("HEAD"),
        cancellable = true)
    public void pushOutOfBlocksHook(CallbackInfo ci)
    {
        BlockPushEvent event = new BlockPushEvent();
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            ci.cancel();
        }
    }

    @Inject(
        method = "isCamera",
        at = @At("HEAD"),
        cancellable = true)
    public void isCurrentViewEntityHook(CallbackInfoReturnable<Boolean> cir)
    {
        if (!((Entity) (Object) this).isSpectator() && SPECTATE.isEnabled())
        {
            cir.setReturnValue(true);
        }
    }

    /**
     * GameRenderer.updateCameraAndRender no longer calls EntityPlayerSP.turn;
     * the mouse deltas now arrive here. Preserves spectate's "turn the render
     * entity instead of the local player" behaviour.
     */
    @Inject(
        method = "changeLookDirection(DD)V",
        at = @At("HEAD"),
        cancellable = true)
    private void spectateTurnHook(double cursorDeltaX,
                                  double cursorDeltaY,
                                  CallbackInfo ci)
    {
        if (!SPECTATE.isEnabled())
        {
            return;
        }
        if (SPECTATE.get().shouldTurn())
        {
            net.minecraft.entity.player.PlayerEntity render =
                SPECTATE.get().getRender();
            if (render != null)
            {
                render.changeLookDirection(cursorDeltaX, cursorDeltaY);
                render.setYaw(render.getYaw());
            }
        }
        ci.cancel();
    }
}
