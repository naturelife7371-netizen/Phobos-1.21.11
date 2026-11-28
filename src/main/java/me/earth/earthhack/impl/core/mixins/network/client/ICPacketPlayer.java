package me.earth.earthhack.impl.core.mixins.network.client;

import me.earth.earthhack.impl.core.hook.PacketOverrideHooks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 1.21.11 stores movement fields in final fields on four packet subtypes. The
 * legacy duck setters therefore cannot write the packet directly; they record
 * an override which {@code MixinEnumConnectionState} applies by rebuilding the
 * same subtype just before the packet codec serialises it.
 *
 * The duck targets the {@link Packet} interface, not the abstract
 * {@link PlayerMoveC2SPacket} class, because Mixin requires interface mixins to
 * target interfaces. The methods still only make sense for movement packets.
 */
@Mixin(Packet.class)
public interface ICPacketPlayer
{
    /** Legacy {@code moving} flag is now {@code changePosition}. */
    default boolean isMoving()
    {
        return ((PlayerMoveC2SPacket) this).changesPosition();
    }

    /** Legacy {@code rotating} flag is now {@code changeLook}. */
    default boolean isRotating()
    {
        return ((PlayerMoveC2SPacket) this).changesLook();
    }

    default void setX(double x)
    {
        overrides(packet()).x = x;
    }

    default void setY(double y)
    {
        overrides(packet()).y = y;
    }

    default void setZ(double z)
    {
        overrides(packet()).z = z;
    }

    default void setYaw(float yaw)
    {
        overrides(packet()).yaw = yaw;
    }

    default void setPitch(float pitch)
    {
        overrides(packet()).pitch = pitch;
    }

    default void setOnGround(boolean onGround)
    {
        overrides(packet()).onGround = onGround;
    }

    default PlayerMoveC2SPacket packet()
    {
        return (PlayerMoveC2SPacket) this;
    }

    private static OverrideState peek(PlayerMoveC2SPacket packet)
    {
        return PacketOverrideHooks.MOVEMENT.get(packet);
    }

    private static OverrideState overrides(PlayerMoveC2SPacket packet)
    {
        return PacketOverrideHooks.MOVEMENT.computeIfAbsent(packet, key -> new OverrideState());
    }

    final class OverrideState
    {
        public Double x;
        public Double y;
        public Double z;
        public Float yaw;
        public Float pitch;
        public Boolean onGround;
    }
}
