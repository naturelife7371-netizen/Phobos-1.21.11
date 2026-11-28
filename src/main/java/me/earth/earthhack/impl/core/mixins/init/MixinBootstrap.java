package me.earth.earthhack.impl.core.mixins.init;

import net.minecraft.Bootstrap;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Bootstrap.class)
public abstract class MixinBootstrap
{
    /* Legacy redirect of `new AdvancementManager` inside Bootstrap.register.
       1.21.11 Bootstrap.initialize never constructs an AdvancementManager, so
       there is no target to adapt; the packet argument resolver keeps its own
       manager instance. */
}
