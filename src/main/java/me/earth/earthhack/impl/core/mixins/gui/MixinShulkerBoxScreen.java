package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.impl.core.ducks.gui.IGuiShulkerBox;

import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 1.21.11 keeps the shulker inventory on the screen handler instead of on the
 * screen itself. Slot 0 still belongs to the shulker inventory and slot 27 is
 * the first player-inventory slot, so both legacy accessors resolve to the
 * exact {@link Inventory} instances used by the screen.
 */
@Mixin(ShulkerBoxScreen.class)
public abstract class MixinShulkerBoxScreen implements IGuiShulkerBox
{
    @Override
    public Inventory getInventory()
    {
        return slot(0).inventory;
    }

    @Override
    public PlayerInventory getPlayerInventory()
    {
        return (PlayerInventory) slot(27).inventory;
    }

    private Slot slot(int index)
    {
        ScreenHandler handler = ((ShulkerBoxScreen) (Object) this)
            .getScreenHandler();
        return handler.slots.get(index);
    }
}
