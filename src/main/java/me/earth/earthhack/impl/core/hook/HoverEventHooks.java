package me.earth.earthhack.impl.core.hook;

import net.minecraft.text.HoverEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Side table used by the HoverEvent interface mixin. */
public final class HoverEventHooks
{
    public static final Map<HoverEvent, Boolean> OFFSETS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private HoverEventHooks()
    {
    }
}
