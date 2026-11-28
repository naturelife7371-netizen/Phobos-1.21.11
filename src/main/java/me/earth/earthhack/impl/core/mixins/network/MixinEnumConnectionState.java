package me.earth.earthhack.impl.core.mixins.network;

import me.earth.earthhack.impl.core.ducks.network.IEnumConnectionState;

import io.netty.buffer.ByteBuf;
import me.earth.earthhack.impl.core.mixins.network.client.ICPacketPlayer;
import me.earth.earthhack.impl.core.mixins.network.client.ICPacketPlayerTryUseItemOnBlock;
import me.earth.earthhack.impl.core.hook.PacketOverrideHooks;
import me.earth.earthhack.pingbypass.protocol.PbPacket;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.handler.EncoderHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.state.NetworkState;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * NetworkState no longer has getFromPacket/getPacketId/STATES_BY_CLASS: custom
 * packets now carry a typed CustomPayload.Id. This hook still converts
 * {@link PbPacket} instances to real packets, and it is also the last safe
 * point to rebuild immutable packets whose legacy duck setters were invoked.
 */
@Mixin(EncoderHandler.class)
public abstract class MixinEnumConnectionState implements IEnumConnectionState
{
    @Override
    @Accessor("state")
    public abstract NetworkState<?> getState();

    @Redirect(
        method = "encode(Lio/netty/channel/ChannelHandlerContext;" +
                 "Lnet/minecraft/network/packet/Packet;Lio/netty/buffer/ByteBuf;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/codec/PacketCodec;" +
                     "encode(Ljava/lang/Object;Ljava/lang/Object;)V"))
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void encodeCustomPacket(PacketCodec codec,
                                   Object buffer,
                                   Object packet)
    {
        // PacketCodec.encode is generic; Mixin sees the erased (Object,Object)
        // descriptor in production and rejects a narrowed handler signature.
        Packet<?> effective = replaceMutablePackets((Packet<?>) packet);
        Object encoded = effective instanceof PbPacket<?> pb
                ? pb.toPacket()
                : effective;
        codec.encode((ByteBuf) buffer, encoded);
    }

    private static Packet<?> replaceMutablePackets(Packet<?> packet)
    {
        if (packet instanceof PlayerMoveC2SPacket move)
        {
            ICPacketPlayer.OverrideState override = PacketOverrideHooks.peekMovement(move);
            if (override != null)
            {
                double x = override.x == null ? move.getX(0.0) : override.x;
                double y = override.y == null ? move.getY(0.0) : override.y;
                double z = override.z == null ? move.getZ(0.0) : override.z;
                float yaw = override.yaw == null ? move.getYaw(0.0F) : override.yaw;
                float pitch = override.pitch == null ? move.getPitch(0.0F) : override.pitch;
                boolean onGround = override.onGround == null
                        ? move.isOnGround()
                        : override.onGround;
                boolean horizontalCollision = move.horizontalCollision();

                if (move.changesPosition())
                {
                    if (move.changesLook())
                    {
                        return new PlayerMoveC2SPacket.Full(
                            x, y, z, yaw, pitch, onGround, horizontalCollision);
                    }

                    return new PlayerMoveC2SPacket.PositionAndOnGround(
                        x, y, z, onGround, horizontalCollision);
                }

                if (move.changesLook())
                {
                    return new PlayerMoveC2SPacket.LookAndOnGround(
                        yaw, pitch, onGround, horizontalCollision);
                }

                return new PlayerMoveC2SPacket.OnGroundOnly(
                    onGround, horizontalCollision);
            }
        }

        if (packet instanceof PlayerInteractBlockC2SPacket interact)
        {
            ICPacketPlayerTryUseItemOnBlock.OverrideState override =
                    PacketOverrideHooks.peekInteractBlock(interact);
            if (override != null)
            {
                Direction facing = override.facing == null
                        ? interact.getBlockHitResult().getSide()
                        : override.facing;
                Hand hand = override.hand == null
                        ? interact.getHand()
                        : override.hand;
                return new PlayerInteractBlockC2SPacket(
                    hand,
                    interact.getBlockHitResult().withSide(facing),
                    interact.getSequence());
            }
        }

        return packet;
    }
}
