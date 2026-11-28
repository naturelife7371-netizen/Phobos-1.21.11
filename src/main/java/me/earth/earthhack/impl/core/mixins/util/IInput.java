package me.earth.earthhack.impl.core.mixins.util;

import net.minecraft.client.input.Input;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Yarn moved the legacy {@code movementVector} field to {@link Input}, where it
 * is protected. The movement-input mixin targets {@code KeyboardInput} because
 * that is the class which overrides {@code tick()}, so it cannot write that
 * field directly. This duck accessor keeps the legacy write behaviour without
 * adding an inherited {@code @Shadow} to the KeyboardInput mixin.
 */
@Mixin(Input.class)
public interface IInput
{
    @Accessor("movementVector")
    void setMovementVector(Vec2f movementVector);
}
