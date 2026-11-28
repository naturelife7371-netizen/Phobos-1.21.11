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
