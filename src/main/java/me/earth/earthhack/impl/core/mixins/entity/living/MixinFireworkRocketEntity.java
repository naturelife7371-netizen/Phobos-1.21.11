package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.impl.core.ducks.entity.living.IEntityFireworkRocket;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FireworkRocketEntity.class)
public abstract class MixinFireworkRocketEntity implements IEntityFireworkRocket
{
    @Override
    @Accessor("shooter")
    public abstract LivingEntity getBoostedEntity();
}
