package me.earth.earthhack.impl.core.mixins.util;

import net.minecraft.text.HoverEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Side table used by {@link MixinHoverEvent}. */
public final class HoverEventHooks
{
    public static final Map<HoverEvent, Boolean> OFFSETS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private HoverEventHooks()
    {
    }
}
