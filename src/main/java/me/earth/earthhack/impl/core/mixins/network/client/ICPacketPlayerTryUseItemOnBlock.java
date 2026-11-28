package me.earth.earthhack.impl.core.mixins.network.client;

import me.earth.earthhack.impl.core.hook.PacketOverrideHooks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The direction is no longer a standalone field; it is part of the immutable
 * {@link net.minecraft.util.hit.BlockHitResult}. Overrides are applied by
 * {@code MixinEnumConnectionState} when the packet is encoded.
 *
 * The duck targets the {@link Packet} interface so Mixin accepts an interface
 * mixin; callers still only cast movement/interaction packets to it.
 */
@Mixin(Packet.class)
public interface ICPacketPlayerTryUseItemOnBlock
{
    default void setFacing(Direction facing)
    {
        overrides(packet()).facing = facing;
    }

    default void setHand(Hand hand)
    {
        overrides(packet()).hand = hand;
    }

    default PlayerInteractBlockC2SPacket packet()
    {
        return (PlayerInteractBlockC2SPacket) this;
    }

    private static OverrideState peek(PlayerInteractBlockC2SPacket packet)
    {
        return PacketOverrideHooks.INTERACT_BLOCK.get(packet);
    }

    private static OverrideState overrides(PlayerInteractBlockC2SPacket packet)
    {
        return PacketOverrideHooks.INTERACT_BLOCK.computeIfAbsent(packet, key -> new OverrideState());
    }

    final class OverrideState
    {
        public Direction facing;
        public Hand hand;
    }
}
