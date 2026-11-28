package me.earth.earthhack.impl.core.mixins.network.server;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.packets.Packets;
import net.minecraft.network.handler.DecoderHandler;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Iterator;
import java.util.List;

/**
 * 1.21.11 decodes ResourcePackSendS2CPacket through a record codec rather than
 * a raw buffer reader. Filtering the decoded output at the decoder RETURN has the
 * same effect as the old readerIndex/cancel hook: the client never sees the
 * resource-pack request while CC Resources is active.
 */
@Mixin(DecoderHandler.class)
public abstract class MixinSPacketResourcePack
{
    private static final ModuleCache<Packets> PACKETS =
            Caches.getModule(Packets.class);

    @Inject(
        method = "decode(Lio/netty/channel/ChannelHandlerContext;" +
                 "Lio/netty/buffer/ByteBuf;Ljava/util/List;)V",
        at = @At("RETURN"))
    public void filterResourcePacks(ChannelHandlerContext context,
                                    ByteBuf buf,
                                    List<Object> out,
                                    CallbackInfo ci)
    {
        if (out.isEmpty()
                || !PACKETS.returnIfPresent(Packets::areCCResourcesActive, false))
        {
            return;
        }

        Iterator<Object> iterator = out.iterator();
        while (iterator.hasNext())
        {
            if (iterator.next() instanceof ResourcePackSendS2CPacket)
            {
                iterator.remove();
            }
        }
    }
}
