package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.impl.core.ducks.util.IClickEvent;
import me.earth.earthhack.impl.core.hook.ClickEventHooks;
import net.minecraft.text.ClickEvent;
import org.spongepowered.asm.mixin.Mixin;

/**
 * ClickEvent is an interface in 1.21.11, so the duck must be an interface
 * mixin. State lives in {@link ClickEventHooks} because interface mixins
 * cannot declare fields.
 */
@Mixin(ClickEvent.class)
public interface MixinClickEvent extends IClickEvent
{
    @Override
    default void setRunnable(Runnable runnable)
    {
        ClickEventHooks.RUNNABLES.put((ClickEvent) this, runnable);
    }

    @Override
    default Runnable getRunnable()
    {
        return ClickEventHooks.RUNNABLES.get((ClickEvent) this);
    }
}
