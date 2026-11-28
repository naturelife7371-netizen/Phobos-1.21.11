package me.earth.earthhack.impl.core.mixins.entity.living.player;

import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayerSP;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/* Kept in its own mixin so the invoker refmap key cannot collide with the
 * sendMovementPackets @Inject entries in MixinEntityPlayerSP. */
@Mixin(ClientPlayerEntity.class)
public abstract class MixinClientPlayerInvoker implements IEntityPlayerSP
{
    @Override
    @Invoker("sendMovementPackets")
    public abstract void invokeSendMovementPackets();
}
