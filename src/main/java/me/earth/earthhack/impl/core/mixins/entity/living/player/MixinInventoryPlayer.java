package me.earth.earthhack.impl.core.mixins.entity.living.player;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.sorter.Sorter;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.entity.player.PlayerInventory;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public abstract class MixinInventoryPlayer
{
    private static final ModuleCache<Sorter> SORTER =
            Caches.getModule(Sorter.class);
    private static final ThreadLocal<Boolean> SORTER_SCROLLING =
            ThreadLocal.withInitial(() -> false);

    @Accessor("selectedSlot")
    abstract int selectedSlotRaw();

    @Accessor("selectedSlot")
    abstract void selectedSlotRaw(int slot);

    /**
     * Legacy setPickedItemStack/pickItem wrote currentItem. 1.21.11 routes all
     * hotbar changes through setSelectedSlot, so the placement lock is applied
     * at that write.
     */
    @Redirect(
        method = "setSelectedSlot(I)V",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/player/PlayerInventory;" +
                     "selectedSlot:I",
            opcode = Opcodes.PUTFIELD))
    public void setSelectedSlotHook(PlayerInventory inventoryPlayer,
                                    int value)
    {
        Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                () -> ((MixinInventoryPlayer) (Object) inventoryPlayer)
                        .selectedSlotRaw(value));
    }

    /**
     * changeCurrentItem no longer exists; mouse-wheel selection calls
     * setSelectedSlot. Resolve the direction from the requested slot and let
     * Sorter replace the vanilla selection when its virtual hotbar is active.
     */
    @Inject(method = "setSelectedSlot(I)V", at = @At("HEAD"),
            cancellable = true)
    public void changeCurrentItemHook(int slot, CallbackInfo ci)
    {
        if (Boolean.TRUE.equals(SORTER_SCROLLING.get()))
        {
            return;
        }

        int direction = direction(selectedSlotRaw(), slot);
        if (direction == 0)
        {
            return;
        }

        SORTER_SCROLLING.set(true);
        try
        {
            if (SORTER.returnIfPresent(s -> s.scroll(direction), false))
            {
                ci.cancel();
            }
        }
        finally
        {
            SORTER_SCROLLING.remove();
        }
    }

    private static int direction(int from, int to)
    {
        if (from == to)
        {
            return 0;
        }
        if (from == 0 && to == PlayerInventory.HOTBAR_SIZE - 1)
        {
            return 1;
        }
        if (from == PlayerInventory.HOTBAR_SIZE - 1 && to == 0)
        {
            return -1;
        }
        return to > from ? 1 : -1;
    }
}
