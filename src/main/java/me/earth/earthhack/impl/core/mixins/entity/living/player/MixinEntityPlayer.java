package me.earth.earthhack.impl.core.mixins.entity.living.player;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayer;
import me.earth.earthhack.impl.core.mixins.entity.living.MixinEntityLivingBase;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.tpssync.TpsSync;
import me.earth.earthhack.impl.util.minecraft.MotionTracker;
import me.earth.earthhack.impl.util.thread.EnchantmentUtil;
import com.mojang.authlib.GameProfile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 1.21.11 port of the old PlayerEntity mixin.
 *
 * <p>onUpdate became tick, getCooldownPeriod became
 * getAttackCooldownProgressPerTick, and the attack sprint redirect moved to
 * setSprinting. isEntityInsideOpaqueBlock was removed by Mojang; see the
 * blocker table in PORT_MIXIN_RENDER_ENTITY.md.</p>
 */
@Mixin(PlayerEntity.class)
public abstract class MixinEntityPlayer extends MixinEntityLivingBase
    implements IEntityPlayer
{
    private static final ModuleCache<TpsSync> TPS_SYNC =
        Caches.getModule(TpsSync.class);
    private static final SettingCache<Boolean, BooleanSetting, TpsSync> ATTACK =
        Caches.getSetting(TpsSync.class, BooleanSetting.class, "Attack", false);

    @Shadow public PlayerInventory inventory;
    @Shadow public ScreenHandler currentScreenHandler;
    @Shadow private static TrackedData<Float> ABSORPTION_AMOUNT;

    /* Mixin keeps the target name remapped through the refmap, and @Mutable
     * removes final so fake players can replace the profile in production. */
    @Shadow @Mutable private GameProfile gameProfile;

    @Unique private MotionTracker motionTracker;
    @Unique private MotionTracker breakMotionTracker;
    @Unique private MotionTracker blockMotionTracker;
    @Unique private int ticksWithoutMotionUpdate;
    @Unique private Float jumpMovementFactor;

    @Override public void setMotionTracker(MotionTracker t) { this.motionTracker = t; }
    @Override public MotionTracker getMotionTracker() { return motionTracker; }
    @Override public MotionTracker getBreakMotionTracker() { return breakMotionTracker; }
    @Override public void setBreakMotionTracker(MotionTracker t) { this.breakMotionTracker = t; }
    @Override public MotionTracker getBlockMotionTracker() { return blockMotionTracker; }
    @Override public void setBlockMotionTracker(MotionTracker t) { this.blockMotionTracker = t; }
    @Override public int getTicksWithoutMotionUpdate() { return ticksWithoutMotionUpdate; }
    @Override public void setTicksWithoutMotionUpdate(int t) { this.ticksWithoutMotionUpdate = t; }

    @Override
    public void setJumpMovementFactor(float jumpMovementFactor)
    {
        this.jumpMovementFactor = jumpMovementFactor;
    }

    @Override
    public void resetJumpMovementFactor()
    {
        this.jumpMovementFactor = 0.02F;
    }

    @Override
    @Accessor("gameProfile")
    public abstract GameProfile getGameProfile();

    @Override
    public void setGameProfile(GameProfile gameProfile)
    {
        this.gameProfile = gameProfile;
    }

    @Override
    public TrackedData<Float> getAbsorption()
    {
        return ABSORPTION_AMOUNT;
    }

    /**
     * Mirrors the legacy {@code @Shadow onUpdate} used by
     * {@link MixinEntityPlayerSP#superUpdate()} so the duck can invoke the
     * target's own {@code tick()} through the mixin superclass chain.
     */
    @Shadow
    public void tick()
    {
        throw new IllegalStateException("tick was not shadowed!");
    }

    @Inject(method = "tick", at = @At("RETURN"))
    public void onUpdateHook(CallbackInfo ci)
    {
        if (shouldCache())
        {
            armorValue = getTotalArmorValue();
            armorToughness = (float) getAttributeValue(
                    EntityAttributes.ARMOR_TOUGHNESS);
            Entity self = (Entity) (Object) this;
            explosionModifier = EnchantmentUtil.getEnchantmentModifierDamage(
                getArmorInventoryList(),
                self.getDamageSources().explosion(null, self));
        }
    }

    @Inject(method = "getAttackCooldownProgressPerTick",
            at = @At("HEAD"),
            cancellable = true)
    public void getCooldownPeriodHook(CallbackInfoReturnable<Float> info)
    {
        if (TPS_SYNC.isEnabled() && ATTACK.getValue())
        {
            info.setReturnValue((float) (
                1.0f / getAttributeValue(EntityAttributes.ATTACK_SPEED)
                     * Managers.TPS.getTps()));
        }
    }

    /**
     * 1.21.11 replaced the mutable {@code jumpMovementFactor} field with the
     * computed {@code getOffGroundSpeed()} result. The duck's nullable override
     * restores the legacy persistent-factor behaviour.
     */
    @Inject(method = "getOffGroundSpeed",
            at = @At("RETURN"),
            cancellable = true)
    public void getOffGroundSpeedHook(CallbackInfoReturnable<Float> info)
    {
        if (jumpMovementFactor != null)
        {
            info.setReturnValue(jumpMovementFactor);
        }
    }
}
