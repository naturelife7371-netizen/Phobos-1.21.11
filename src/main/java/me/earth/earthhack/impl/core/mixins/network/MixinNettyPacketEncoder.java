package me.earth.earthhack.impl.core.mixins.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.logger.Logger;
import me.earth.earthhack.impl.modules.misc.logger.util.LoggerMode;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.handler.EncoderHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.state.NetworkState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EncoderHandler.class)
public abstract class MixinNettyPacketEncoder
{
    private static final ModuleCache<Logger> LOGGER_MODULE =
            Caches.getModule(Logger.class);

    @Shadow
    @Final
    private NetworkState<?> state;

    @Inject(
        method = "encode(Lio/netty/channel/ChannelHandlerContext;" +
                 "Lnet/minecraft/network/packet/Packet;Lio/netty/buffer/ByteBuf;)V",
        at = @At("RETURN"))
    public void encodeHook(ChannelHandlerContext context,
                           Packet<?> packet,
                           ByteBuf buffer,
                           CallbackInfo ci)
    {
        if (this.state.side() == NetworkSide.SERVERBOUND
            && LOGGER_MODULE.isEnabled()
            && LOGGER_MODULE.get().getMode() == LoggerMode.Buffer)
        {
            if (buffer.readableBytes() == 0)
            {
                Earthhack.getLogger()
                         .warn("Packet " + packet.getClass().getName()
                               + " has no readable bytes!");
                return;
            }

            int writerIndex = buffer.writerIndex();
            int readerIndex = buffer.readerIndex();
            PacketByteBuf packetBuffer = new PacketByteBuf(buffer);

            try
            {
                Packet<?> decoded = this.state.codec().decode(packetBuffer);
                if (packetBuffer.readableBytes() > 0)
                {
                    Earthhack.getLogger().warn("Packet: "
                            + decoded.getClass().getName()
                            + " : " + packet.getClass().getName()
                            + " has leftover bytes in the PacketByteBuf!");
                }

                LOGGER_MODULE.get().logPacket(decoded,
                        "Originally: " + packet.getClass().getName() + ", ",
                        false,
                        true);
            }
            catch (Exception e)
            {
                Earthhack.getLogger().warn("Couldn't decode packet "
                        + packet.getClass().getName(), e);
            }
            finally
            {
                buffer.resetReaderIndex();
                if (buffer.readerIndex() != readerIndex
                        || buffer.writerIndex() != writerIndex)
                {
                    Earthhack.getLogger().error(
                        "Indices are not matching for packet: "
                            + packet.getClass().getName()
                            + "! ReaderIndex: " + readerIndex + ", now: "
                            + buffer.readerIndex() + ", WriterIndex: "
                            + writerIndex + ", now: " + buffer.writerIndex());
                }
            }
        }
    }
}
