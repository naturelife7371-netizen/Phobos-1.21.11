package me.earth.earthhack.impl.core.mixins.network.client;

import me.earth.earthhack.impl.core.ducks.network.IC00Handshake;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * HandshakeC2SPacket is now a record: {@code ip} became {@code address} and
 * the legacy direct buffer writer became {@code write}. The FML-marker redirect
 * still runs at the same wire position, just against the modern method names.
 */
@Mixin(HandshakeC2SPacket.class)
public abstract class MixinC00Handshake implements IC00Handshake
{
    @Shadow
    private String address;

    private boolean cancel;

    @Override
    @Accessor("address")
    public abstract void setIP(String ip);

    @Override
    @Accessor("port")
    public abstract void setPort(int port);

    @Override
    public String getIp()
    {
        return address;
    }

    @Override
    @Accessor("port")
    public abstract int getPort();

    @Override
    public void cancelFML(boolean cancel)
    {
        this.cancel = cancel;
    }

    @Redirect(
        method = "write(Lnet/minecraft/network/PacketByteBuf;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/PacketByteBuf;writeString" +
                     "(Ljava/lang/String;)" +
                     "Lnet/minecraft/network/PacketByteBuf;"))
    public PacketByteBuf writePacketDataHook(PacketByteBuf buffer, String string)
    {
        buffer.writeString(cancel ? this.address : string);
        return buffer;
    }
}
