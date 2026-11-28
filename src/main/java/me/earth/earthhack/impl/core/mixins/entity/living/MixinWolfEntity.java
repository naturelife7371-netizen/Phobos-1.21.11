package me.earth.earthhack.impl.core.mixins.entity.living;

import me.earth.earthhack.impl.core.ducks.entity.living.IEntityWolf;

import net.minecraft.entity.passive.WolfEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WolfEntity.class)
public abstract class MixinWolfEntity implements IEntityWolf
{
    @Override
    @Accessor("furWet")
    public abstract boolean getIsWet();

    @Override
    @Accessor("furWet")
    public abstract void setIsWet(boolean wet);
}
