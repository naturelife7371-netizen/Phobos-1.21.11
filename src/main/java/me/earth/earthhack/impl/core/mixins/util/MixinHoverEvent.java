package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.impl.core.ducks.util.IHoverEvent;
import me.earth.earthhack.impl.core.hook.HoverEventHooks;
import net.minecraft.text.HoverEvent;
import org.spongepowered.asm.mixin.Mixin;

/**
 * HoverEvent is an interface in 1.21.11, so the offset state lives in
 * {@link HoverEventHooks} instead of an injected instance field.
 */
@Mixin(HoverEvent.class)
public interface MixinHoverEvent extends IHoverEvent
{
    @Override
    default HoverEvent setOffset(boolean offset)
    {
        HoverEventHooks.OFFSETS.put((HoverEvent) this, offset);
        return HoverEvent.class.cast(this);
    }

    @Override
    default boolean hasOffset()
    {
        Boolean offset = HoverEventHooks.OFFSETS.get((HoverEvent) this);
        return offset != null && offset;
    }
}
