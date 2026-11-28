package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.impl.core.ducks.gui.IGuiContainer;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.21.11 renamed the hovered slot to {@code focusedSlot}.
 */
@Mixin(HandledScreen.class)
public abstract class MixinGuiContainer implements IGuiContainer
{
    @Override
    @Accessor("focusedSlot")
    public abstract Slot getHoveredSlot();
}
