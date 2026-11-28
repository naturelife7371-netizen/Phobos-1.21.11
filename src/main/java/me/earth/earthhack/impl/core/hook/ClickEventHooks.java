package me.earth.earthhack.impl.core.hook;

import net.minecraft.text.ClickEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Side table used by the ClickEvent interface mixin. */
public final class ClickEventHooks
{
    public static final Map<ClickEvent, Runnable> RUNNABLES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private ClickEventHooks()
    {
    }
}
