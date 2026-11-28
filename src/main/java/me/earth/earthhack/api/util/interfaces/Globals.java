package me.earth.earthhack.api.util.interfaces;

import net.minecraft.client.MinecraftClient;

import java.util.Objects;

/**
 * Convenience interface so we don't have to
 * {@link MinecraftClient#getInstance()} everywhere.
 */
public interface Globals
{
    /** Minecraft Instance. */
    MinecraftClient mc = Objects.requireNonNull(MinecraftClient.getInstance());

}
