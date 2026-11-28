package me.earth.earthhack.impl.core.mixins.input;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.sorter.Sorter;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.Scroller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Restores the legacy runTickMouse hotbar mapping for mouse-wheel scrolling.
 * 1.21.11 performs the scroll in {@link Mouse#onMouseScroll}, so the mapping is
 * applied to the index returned by {@link Scroller#scrollCycling}.
 */
@Mixin(Mouse.class)
public abstract class MixinMouseScroll
{
    private static final ModuleCache<Sorter> SORTER =
            Caches.getModule(Sorter.class);

    @Redirect(
            method = "onMouseScroll(JDD)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/input/Scroller;scrollCycling(DII)I"))
    private int scrollCyclingHook(double amount, int currentSlot, int hotbarSize)
    {
        int scrolled = Scroller.scrollCycling(amount, currentSlot, hotbarSize);
        try
        {
            Locks.PLACE_SWITCH_LOCK.lock();
            return SORTER.returnIfPresent(s -> s.getHotbarMapping(scrolled), scrolled);
        }
        finally
        {
            Locks.PLACE_SWITCH_LOCK.unlock();
        }
    }
}
