package me.earth.earthhack.impl.core.mixins.world;

import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the sequence counter vanilla uses for sequenced block-interaction
 * packets. The original port hard-coded 0, which strict 1.21 servers can
 * reject as a stale/out-of-order interaction.
 */
@Mixin(ClientWorld.class)
public interface IClientWorldPendingUpdates
{
    @Accessor("pendingUpdateManager")
    PendingUpdateManager getPendingUpdateManager();
}
