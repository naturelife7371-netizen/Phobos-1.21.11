package me.earth.earthhack.impl.core.mixins.util;

import net.minecraft.text.ClickEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Side table used by {@link MixinClickEvent} (interface mixins cannot hold fields). */
public final class ClickEventHooks
{
    public static final Map<ClickEvent, Runnable> RUNNABLES =
            Collections.synchronizedMap(new WeakHashMap<>());

    private ClickEventHooks()
    {
    }
}
