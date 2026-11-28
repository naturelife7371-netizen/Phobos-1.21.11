package me.earth.earthhack.impl.core.mixins.settings;

import net.minecraft.client.option.KeyBinding;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(KeyBinding.class)
public abstract class MixinKeyBinding
{
    /* Legacy unpressKey no longer exists in 1.21.11 (KeyBinding now uses
       static unpressAll()/setPressed(boolean)). The original handler body was
       already commented out, so there is no behaviour to port. */
}
