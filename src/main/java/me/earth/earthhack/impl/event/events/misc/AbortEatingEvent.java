package me.earth.earthhack.impl.event.events.misc;

import net.minecraft.entity.player.PlayerEntity;

/**
 * Doesn't necessarily mean eating,
 * you need to check via
 * {@link PlayerEntity#getStackInHand(net.minecraft.util.Hand)}.
 */
public class AbortEatingEvent { }
