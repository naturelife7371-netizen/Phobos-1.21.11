package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.impl.core.ducks.util.ITimer;

import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Legacy Timer -> RenderTickCounter.Dynamic (the client timer in 1.21.11). */
@Mixin(RenderTickCounter.Dynamic.class)
public abstract class MixinTimer implements ITimer
{
    @Override
    @Mutable
    @Accessor(value = "tickTime")
    public abstract void setTickLength(float length);
}
