package me.earth.earthhack.impl.core.mixins.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.packets.Packets;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.network.handler.DecoderHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DecoderHandler.class)
public abstract class MixinNettyPacketDecoder
{
    private static final ModuleCache<Packets> PACKETS =
            Caches.getModule(Packets.class);

    @Inject(
        method = "decode(Lio/netty/channel/ChannelHandlerContext;" +
                 "Lio/netty/buffer/ByteBuf;Ljava/util/List;)V",
        at = @At("RETURN"))
    public void decodeHook(ChannelHandlerContext context,
                                   ByteBuf buf,
                                   List<Object> out,
                                   CallbackInfo ci)
    {
        int readable = buf.readableBytes();
        if (readable > 0
                && PACKETS.returnIfPresent(Packets::isNoKickActive, false))
        {
            Object packet = out.isEmpty() ? "unknown" : out.get(out.size() - 1);
            String name = packet instanceof Class<?> type
                    ? type.getName()
                    : packet.getClass().getName();

            ChatUtil.sendMessage("<Packets>"
                    + TextColor.RED
                    + " ("
                    + name
                    + ") was larger than expected, found "
                    + readable
                    + " bytes extra whilst reading packet.");

            buf.readerIndex(buf.writerIndex());
        }
    }
}
