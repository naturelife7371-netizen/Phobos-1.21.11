package me.earth.earthhack.impl.core.mixins.entity;

import me.earth.earthhack.impl.core.ducks.entity.IEntityArrow;

import net.minecraft.entity.projectile.PersistentProjectileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PersistentProjectileEntity.class)
public abstract class MixinArrowEntity implements IEntityArrow
{
    @Override
    @Invoker("isInGround")
    public abstract boolean isInGround();
}
