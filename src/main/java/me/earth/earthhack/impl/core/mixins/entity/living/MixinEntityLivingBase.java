package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.ducks.entity.IEntityLivingBase;
import me.earth.earthhack.impl.core.ducks.entity.IEntityNoInterp;
import me.earth.earthhack.impl.core.mixins.entity.MixinEntity;
import me.earth.earthhack.impl.event.events.misc.DeathEvent;
import me.earth.earthhack.impl.event.events.movement.LiquidJumpEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.nointerp.NoInterp;
import me.earth.earthhack.impl.modules.movement.elytraflight.ElytraFlight;
import me.earth.earthhack.impl.modules.movement.elytraflight.mode.ElytraMode;
import me.earth.earthhack.impl.modules.player.fasteat.FastEat;
import me.earth.earthhack.impl.modules.player.fasteat.mode.FastEatMode;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.util.minecraft.ICachedDamage;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.impl.util.thread.EnchantmentUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 1.21.11 port of the old EntityLivingBase mixin.
 *
 * <p>Legacy field reads, onUpdate/onItemUseFinish/knockBack/notifyDataManagerChange
 * and the fluid-jump methods were replaced by the 1.21.11 equivalents documented
 * in PORT_MIXIN_RENDER_ENTITY.md. Hooks with no surviving target are recorded
 * there rather than faked.</p>
 */
@Mixin(LivingEntity.class)
public abstract class MixinEntityLivingBase extends MixinEntity
        implements IEntityLivingBase, IEntityNoInterp, ICachedDamage
{
    private static final ModuleCache<ElytraFlight> ELYTRA_FLIGHT =
            Caches.getModule(ElytraFlight.class);
    private static final ModuleCache<FastEat> FAST_EAT =
            Caches.getModule(FastEat.class);
    private static final ModuleCache<NoInterp> NOINTERP =
            Caches.getModule(NoInterp.class);
    private static final ModuleCache<Spectate> SPECTATE =
            Caches.getModule(Spectate.class);

    @Shadow @Final private static TrackedData<Float> HEALTH;
    @Shadow public float sidewaysSpeed;
    @Shadow public float forwardSpeed;
    @Shadow protected int itemUseTimeLeft;
    @Shadow protected ItemStack activeItemStack;

    protected double noInterpX;
    protected double noInterpY;
    protected double noInterpZ;
    protected int noInterpPositionIncrements;
    protected float noInterpPrevSwing;
    protected float noInterpSwingAmount;
    protected float noInterpSwing;
    protected float lowestDura = Float.MAX_VALUE;
    protected boolean noInterping = true;

    protected int armorValue = Integer.MAX_VALUE;
    protected float armorToughness = Float.MAX_VALUE;
    protected int explosionModifier = Integer.MAX_VALUE;

    @Shadow public abstract EntityAttributeInstance getAttributeInstance(
        RegistryEntry<EntityAttribute> attribute);
    @Shadow public abstract int getArmor();
    @Shadow public abstract ItemStack getEquippedStack(EquipmentSlot slot);
    @Shadow public abstract double getAttributeValue(RegistryEntry<EntityAttribute> attribute);
    @Shadow public abstract Hand getActiveHand();
    @Shadow public abstract void stopUsingItem();
    @Shadow protected abstract void consumeItem();

    @Override
    @Invoker("getHandSwingDuration")
    public abstract int armSwingAnimationEnd();

    @Override
    @Accessor("lastAttackedTime")
    public abstract int getTicksSinceLastSwing();

    @Override
    @Accessor("itemUseTimeLeft")
    public abstract int getActiveItemStackUseCount();

    @Override
    @Accessor("lastAttackedTime")
    public abstract void setTicksSinceLastSwing(int ticks);

    @Override
    @Accessor("itemUseTimeLeft")
    public abstract void setActiveItemStackUseCount(int count);

    @Override
    public boolean getElytraFlag()
    {
        return getFlag(7);
    }

    @Override
    public double getNoInterpX()
    {
        return isNoInterping() ? noInterpX : ((Entity) (Object) this).getX();
    }

    @Override
    public double getNoInterpY()
    {
        return isNoInterping() ? noInterpY : ((Entity) (Object) this).getY();
    }

    @Override
    public double getNoInterpZ()
    {
        return isNoInterping() ? noInterpZ : ((Entity) (Object) this).getZ();
    }

    @Override public void setNoInterpX(double x) { this.noInterpX = x; }
    @Override public void setNoInterpY(double y) { this.noInterpY = y; }
    @Override public void setNoInterpZ(double z) { this.noInterpZ = z; }
    @Override public int getPosIncrements() { return noInterpPositionIncrements; }
    @Override public void setPosIncrements(int i) { this.noInterpPositionIncrements = i; }
    @Override public float getNoInterpSwingAmount() { return noInterpSwingAmount; }
    @Override public float getNoInterpSwing() { return noInterpSwing; }
    @Override public float getNoInterpPrevSwing() { return noInterpPrevSwing; }
    @Override public void setNoInterpSwingAmount(float f) { this.noInterpSwingAmount = f; }
    @Override public void setNoInterpSwing(float f) { this.noInterpSwing = f; }
    @Override public void setNoInterpPrevSwing(float f) { this.noInterpPrevSwing = f; }

    @Override
    public boolean isNoInterping()
    {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        return !((Entity) (Object) this).hasVehicle()
                && noInterping
                && (player == null || !player.hasVehicle());
    }

    @Override public void setNoInterping(boolean b) { this.noInterping = b; }
    @Override public void setLowestDura(float f) { this.lowestDura = f; }
    @Override public float getLowestDurability() { return lowestDura; }

    /** Legacy EntityLivingBase#getTotalArmorValue. */
    public int getTotalArmorValue()
    {
        return getArmor();
    }

    /** Legacy EntityLivingBase#getArmorInventoryList. */
    public Iterable<ItemStack> getArmorInventoryList()
    {
        return List.of(getEquippedStack(EquipmentSlot.FEET),
                       getEquippedStack(EquipmentSlot.LEGS),
                       getEquippedStack(EquipmentSlot.CHEST),
                       getEquippedStack(EquipmentSlot.HEAD));
    }

    @Override
    public int getArmorValue()
    {
        return shouldCache() ? armorValue : getTotalArmorValue();
    }

    @Override
    public float getArmorToughness()
    {
        return shouldCache()
            ? armorToughness
            : (float) getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
    }

    @Override
    public int getExplosionModifier(net.minecraft.entity.damage.DamageSource source)
    {
        return shouldCache()
            ? explosionModifier
            : EnchantmentUtil.getEnchantmentModifierDamage(
                getArmorInventoryList(), source);
    }

    /** Legacy knockBack(Entity,float,double,double) -> takeKnockback. */
    @Inject(method = "takeKnockback", at = @At("HEAD"), cancellable = true)
    private void knockBackHook(double strength,
                               double xRatio,
                               double zRatio,
                               CallbackInfo ci)
    {
        if ((Object) this instanceof OtherClientPlayerEntity)
        {
            ci.cancel();
        }
    }

    /**
     * Legacy onUpdate FIELD posX/Z reads. 1.21.11 tick() has no getX/getZ calls
     * to redirect, so the interpolation is applied once at the tick head.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    public void updateHook(CallbackInfo ci)
    {
        NoInterp.update(NOINTERP.get(), (Entity) (Object) this);
    }

    @Inject(method = "isGliding", at = @At("HEAD"), cancellable = true)
    public void isElytraFlyingHook(CallbackInfoReturnable<Boolean> info)
    {
        if ((Object) this instanceof ClientPlayerEntity
                && ELYTRA_FLIGHT.isEnabled()
                && ELYTRA_FLIGHT.returnIfPresent(
                    ElytraFlight::getMode, null) == ElytraMode.Packet)
        {
            info.setReturnValue(false);
        }
    }

    /* 1.21.11 delivers one tracked data change at a time instead of the old
     * list of SerializedEntry objects. HEALTH is checked at RETURN so the
     * event sees the value that was just applied. */
    @Inject(method = "onTrackedDataSet", at = @At("RETURN"))
    public void notifyDataManagerChangeHook(TrackedData<?> data,
                                            CallbackInfo info)
    {
        if (data == HEALTH
            && ((LivingEntity) (Object) this).getHealth() <= 0.0f
            && ((Entity) (Object) this).getEntityWorld().isClient())
        {
            Bus.EVENT_BUS.post(new DeathEvent((LivingEntity) (Object) this));
        }
    }

    @Inject(method = "travelInWater", at = @At("HEAD"), cancellable = true)
    public void handleJumpWaterHook(Vec3d movement,
                                    double gravity,
                                    boolean jumping,
                                    double speed,
                                    CallbackInfo info)
    {
        LiquidJumpEvent event =
            new LiquidJumpEvent((LivingEntity) (Object) this);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            info.cancel();
        }
    }

    @Inject(method = "travelInLava", at = @At("HEAD"), cancellable = true)
    public void handleJumpLavaHook(Vec3d movement,
                                   double gravity,
                                   boolean jumping,
                                   double speed,
                                   CallbackInfo info)
    {
        LiquidJumpEvent event =
            new LiquidJumpEvent((LivingEntity) (Object) this);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            info.cancel();
        }
    }

    /** Legacy stopUsingItem redirect -> 1.21.11 consumeItem inside tickItemStackUsage. */
    @Redirect(method = "tickItemStackUsage",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/entity/LivingEntity;" +
                                "consumeItem()V"))
    public void resetActiveHandHook(LivingEntity base)
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (base.getEntityWorld().isClient()
                && FAST_EAT.isEnabled()
                && base instanceof ClientPlayerEntity
                && mc.isInSingleplayer() == false
                && FAST_EAT.returnIfPresent(
                    FastEat::getMode, null) == FastEatMode.NoDelay
                && activeItemStack.getComponents()
                    .get(DataComponentTypes.FOOD) instanceof FoodComponent)
        {
            itemUseTimeLeft = 0;
            ((ClientPlayerEntity) base).networkHandler.sendPacket(
                new PlayerInteractItemC2SPacket(
                    base.getActiveHand(), PacketUtil.nextSequence(),
                    base.getYaw(), base.getPitch()));
        }
        else
        {
            this.consumeItem();
        }
    }

    @Inject(method = "swingHand(Lnet/minecraft/util/Hand;)V",
            at = @At("HEAD"))
    public void swingArmHook(Hand hand, CallbackInfo ci)
    {
        if ((Object) this instanceof ClientPlayerEntity && SPECTATE.isEnabled())
        {
            PlayerEntity fake = SPECTATE.returnIfPresent(Spectate::getFake, null);
            if (fake != null)
            {
                fake.swingHand(hand);
            }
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
}
