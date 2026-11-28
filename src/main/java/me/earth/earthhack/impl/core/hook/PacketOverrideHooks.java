package me.earth.earthhack.impl.core.hook;

import me.earth.earthhack.impl.core.mixins.network.client.ICPacketPlayer;
import me.earth.earthhack.impl.core.mixins.network.client.ICPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Side tables used by the packet interface ducks. */
public final class PacketOverrideHooks
{
    public static final Map<PlayerMoveC2SPacket, ICPacketPlayer.OverrideState> MOVEMENT =
            Collections.synchronizedMap(new WeakHashMap<>());
    public static final Map<PlayerInteractBlockC2SPacket,
            ICPacketPlayerTryUseItemOnBlock.OverrideState> INTERACT_BLOCK =
            Collections.synchronizedMap(new WeakHashMap<>());

    public static ICPacketPlayer.OverrideState peekMovement(
            PlayerMoveC2SPacket packet)
    {
        return MOVEMENT.get(packet);
    }

    public static ICPacketPlayerTryUseItemOnBlock.OverrideState
            peekInteractBlock(PlayerInteractBlockC2SPacket packet)
    {
        return INTERACT_BLOCK.get(packet);
    }

    private PacketOverrideHooks()
    {
    }
}
