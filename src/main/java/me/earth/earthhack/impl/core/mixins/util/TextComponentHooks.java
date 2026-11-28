package me.earth.earthhack.impl.core.mixins.util;

import net.minecraft.text.Text;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

/** Side tables used by {@link MixinTextComponentBase}. */
public final class TextComponentHooks
{
    public static final Map<Text, Supplier<String>> FORMAT_HOOKS =
            Collections.synchronizedMap(new WeakHashMap<>());
    public static final Map<Text, Supplier<String>> UNFORMAT_HOOKS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private TextComponentHooks()
    {
    }
}
