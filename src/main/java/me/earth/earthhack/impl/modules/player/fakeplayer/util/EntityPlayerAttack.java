package me.earth.earthhack.impl.modules.player.fakeplayer.util;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.entity.IEntityOtherPlayerMP;
import me.earth.earthhack.impl.core.ducks.entity.IEntityRemoteAttack;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.damage.DamageSource;

import java.util.function.BooleanSupplier;

public class EntityPlayerAttack extends OtherClientPlayerEntity
        implements Globals, IEntityOtherPlayerMP, IEntityRemoteAttack
{
    private BooleanSupplier remoteSupplier = () -> true;

    @SuppressWarnings("unused")
    public EntityPlayerAttack(ClientWorld worldIn)
    {
        this(worldIn, mc.player.getGameProfile());
    }

    public EntityPlayerAttack(ClientWorld worldIn, GameProfile gameProfileIn)
    {
        super(worldIn, gameProfileIn);
    }

    @Override
    public void tick()
    {
        super.tick();
    }

    @Override
    protected void scheduleVelocityUpdate()
    {
        /* NOOP */
    }

    @Override
    public boolean shouldRemoteAttack()
    {
        return remoteSupplier.getAsBoolean();
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public void takeKnockback(double strength, double xRatio, double zRatio)
    {
        // NOOP
    }

    @Override
    public boolean attackEntitySuper(DamageSource source, float amount)
    {
        // 1.21.11's OtherClientPlayerEntity.clientDamage(source) is a literal
        // "return true": client-side entities no longer receive damage from
        // the server. Calling it from the hook re-entered the same hook and
        // produced the StackOverflowError. Apply the legacy client-side
        // damage here instead, using LivingEntity's own armor/resistance
        // calculation, so FakePlayer still loses health and EntityPlayerPop
        // still pops a totem when hit.
        if (amount <= 0.0F || getHealth() <= 0.0F)
        {
            return false;
        }

        float damage = applyArmorToDamage(source, amount);
        damage = modifyAppliedDamage(source, damage);
        if (damage <= 0.0F)
        {
            return true;
        }

        float absorption = getAbsorptionAmount();
        setAbsorptionAmount(Math.max(0.0F, absorption - damage));
        damage = Math.max(0.0F, damage - absorption);
        if (damage > 0.0F)
        {
            setHealth(Math.max(0.0F, getHealth() - damage));
        }

        return true;
    }

    @Override
    public boolean returnFromSuperAttack(DamageSource source, float amount)
    {
        IEntityOtherPlayerMP.super.returnFromSuperAttack(source, amount);
        return true;
    }

    @Override
    public boolean shouldAttackSuper()
    {
        return true;
    }

    /**
     * Yarn 1.21.11 has no Entity.attackEntityFrom; the duck interface keeps the
     * original call site while routing through the super-attack hook.
     */
    public boolean attackEntityFrom(DamageSource source, float amount)
    {
        return returnFromSuperAttack(source, amount);
    }

    public void setRemoteSupplier(BooleanSupplier remoteSupplier)
    {
        this.remoteSupplier = remoteSupplier;
    }
}
