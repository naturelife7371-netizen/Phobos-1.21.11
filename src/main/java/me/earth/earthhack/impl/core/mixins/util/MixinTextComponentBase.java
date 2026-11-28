package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.impl.core.ducks.util.ITextComponentBase;
import me.earth.earthhack.impl.core.hook.TextComponentHooks;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Supplier;

/**
 * Text is an interface in 1.21.11 and the legacy getFormattedText /
 * getUnformattedText methods were replaced by getString(), so the hooks live
 * in {@link TextComponentHooks} and both legacy hooks are honoured by the
 * remaining string conversion.
 */
@Mixin(Text.class)
public interface MixinTextComponentBase extends ITextComponentBase, Text
{
    @Override
    default void setFormattingHook(Supplier<String> hook)
    {
        if (hook == null)
        {
            TextComponentHooks.FORMAT_HOOKS.remove((Text) this);
        }
        else
        {
            TextComponentHooks.FORMAT_HOOKS.put((Text) this, hook);
        }
    }

    @Override
    default void setUnFormattedHook(Supplier<String> hook)
    {
        if (hook == null)
        {
            TextComponentHooks.UNFORMAT_HOOKS.remove((Text) this);
        }
        else
        {
            TextComponentHooks.UNFORMAT_HOOKS.put((Text) this, hook);
        }
    }

    @Override
    default Text copyNoSiblings()
    {
        Text copy = this.copy();
        copy.getSiblings().clear();
        return copy;
    }
}
