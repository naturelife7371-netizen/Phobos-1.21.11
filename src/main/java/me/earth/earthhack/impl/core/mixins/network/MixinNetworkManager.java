package me.earth.earthhack.impl.core.mixins.network;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.core.ducks.network.INetworkManager;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.modules.client.accountspoof.ListenerLoginStart;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.logger.Logger;
import me.earth.earthhack.impl.modules.misc.logger.util.LoggerMode;
import me.earth.earthhack.impl.modules.misc.packetdelay.PacketDelay;
import me.earth.earthhack.impl.util.mcp.MappingProvider;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.TimeUnit;

@Mixin(ClientConnection.class)
public abstract class MixinNetworkManager implements INetworkManager
{
    private static final ModuleCache<Logger> LOGGER_MODULE =
            Caches.getModule(Logger.class);

    private static final ModuleCache<PacketDelay> PACKET_DELAY =
            Caches.getModule(PacketDelay.class);

    @Shadow
    public abstract boolean isOpen();

    @Shadow
    public abstract void flush();

    /**
     * Final write path in 1.21.11 (replaces dispatchPacket). Calling this
     * directly keeps sendPacketNoEvent from producing PacketEvent.Send.
     */
    @Shadow
    private void sendInternal(Packet<?> packet,
                              ChannelFutureListener listener,
                              boolean flush) { }

    @Shadow
    private PacketListener packetListener;

    @Shadow
    public abstract void send(Packet<?> packet);

    @Shadow @Final private NetworkSide side;

    /**
     * The legacy Post hook lived on dispatchPacket, which a cancelled send
     * never reached. Remember cancellation from the HEAD hook so the RETURN
     * hook cannot emit a Post event for a packet that was not sent.
     */
    @Unique
    private final ThreadLocal<Boolean> earthHackSendCancelled =
            ThreadLocal.withInitial(() -> Boolean.FALSE);

    @Override
    public Packet<?> sendPacketNoEvent(Packet<?> packetIn)
    {
        return sendPacketNoEvent(packetIn, true);
    }

    @Override
    public Packet<?> sendPacketNoEvent(Packet<?> packet, boolean post)
    {
        if (LOGGER_MODULE.isEnabled()
                && LOGGER_MODULE.get().getMode() == LoggerMode.Normal)
        {
            LOGGER_MODULE.get().logPacket(packet,
                    "Sending (No Event) Post: " + post + ", ", false, true);
        }

        PacketEvent.NoEvent<?> event = getNoEvent(packet, post);
        Bus.EVENT_BUS.post(event, packet.getClass());
        if (event.isCancelled())
        {
            return packet;
        }

        if (this.isOpen())
        {
            this.flush();
            // The boolean is the vanilla flush flag: post == true matches the
            // legacy dispatchPacket path, post == false the silent write path.
            this.sendInternal(packet, null, post);

            // The legacy dispatchPacket RETURN hook emitted Post for
            // sendPacketNoEvent(..., true) as well.
            if (post)
            {
                Bus.EVENT_BUS.post(getPost(packet), packet.getClass());
            }

            return packet;
        }

        return null;
    }

    @Override
    public boolean isPingBypass()
    {
        return false;
    }

    @Override
    public NetworkSide getPacketDirection()
    {
        return side;
    }

    /** Immutable 1.21.11 login packets are replaced, never mutated. */
    @ModifyVariable(
        method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
        at = @At("HEAD"),
        argsOnly = true)
    private Packet<?> replaceLoginHelloPacket(Packet<?> packet)
    {
        return ListenerLoginStart.spoof(packet);
    }

    /**
     * All public send overloads funnel into this terminal overload, so a
     * single HEAD hook keeps one typed PacketEvent.Send per logical send.
     */
    @Inject(
        method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
        at = @At("HEAD"),
        cancellable = true)
    public void onSendPacketPre(Packet<?> packet,
                                @Nullable ChannelFutureListener listener,
                                boolean flush,
                                CallbackInfo info)
    {
        onSendPacket(packet, info);
        boolean cancelled = info.isCancelled();
        this.earthHackSendCancelled.set(cancelled);
        if (cancelled)
        {
            this.earthHackSendCancelled.remove();
        }
    }

    public void onSendPacket(Packet<?> packet, CallbackInfo ci) {
        if (PACKET_DELAY.isEnabled()
            && !PACKET_DELAY.get().packets.contains(packet)
            && PACKET_DELAY.get().isPacketValid(
            MappingProvider.simpleName(packet.getClass())))
        {
            ci.cancel();
            PACKET_DELAY.get().service.schedule(() ->
            {
                PACKET_DELAY.get().packets.add(packet);
                send(packet);
                PACKET_DELAY.get().packets.remove(packet);
            }, PACKET_DELAY.get().getDelay(), TimeUnit.MILLISECONDS);
            return;
        }

        PacketEvent.Send<?> event = getSendEvent(packet);
        Bus.EVENT_BUS.post(event, packet.getClass());

        if (event.isCancelled())
        {
            ci.cancel();
        }
    }

    @Inject(
        method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
        at = @At("RETURN"))
    public void onSendPacketPost(
          final Packet<?> packetIn,
          @Nullable final ChannelFutureListener listener,
          boolean flush,
          CallbackInfo info)
    {
        boolean cancelled = this.earthHackSendCancelled.get();
        this.earthHackSendCancelled.remove();
        if (!cancelled)
        {
            PacketEvent.Post<?> event = getPost(packetIn);
            Bus.EVENT_BUS.post(event, packetIn.getClass());
        }
    }

    /**
     * target = {@link Packet#apply(PacketListener)} via
     * ClientConnection.handlePacket(Packet, PacketListener).
     */
    @Inject(
        method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/ClientConnection;handlePacket" +
                     "(Lnet/minecraft/network/packet/Packet;" +
                     "Lnet/minecraft/network/listener/PacketListener;)V",
            shift = At.Shift.BEFORE),
        cancellable = true)
    @SuppressWarnings("unchecked")
    public void onChannelRead(ChannelHandlerContext context,
                              Packet<?> packet,
                              CallbackInfo info)
    {
        PacketEvent.Receive<?> event = getReceive(packet);

        try
        {
            Bus.EVENT_BUS.post(event, packet.getClass());
        }
        catch (Throwable t) // TODO: find all causes and fix them!
        {
            t.printStackTrace();
        }

        if (event.isCancelled())
        {
            info.cancel();
            return;
        }

        // handleResourcePack was moved to ClientCommonNetworkHandler in
        // 1.21.11; validate at the same point (after Receive, before apply).
        if (!validateResourcePack(packet))
        {
            info.cancel();
            return;
        }

        if (!event.getPostEvents().isEmpty())
        {
            try
            {
                ((Packet<PacketListener>) packet).apply(this.packetListener);
            }
            catch (net.minecraft.network.OffThreadException e)
            {
                // Could use @Redirect instead, but @Inject breaks less
            }

            for (Runnable runnable : event.getPostEvents())
            {
                // TODO: check that this fix didn't break anything
                // Scheduler.getInstance().scheduleAsynchronously(runnable);
                MinecraftClient.getInstance().execute(runnable);
            }

            info.cancel();
        }
    }

    private boolean validateResourcePack(Packet<?> packet)
    {
        if (packet instanceof ResourcePackSendS2CPacket pack)
        {
            String url = pack.url();
            String hash = pack.hash();
            if (url == null || url.isEmpty() || hash == null || hash.isEmpty())
            {
                this.send(new ResourcePackStatusC2SPacket(
                    pack.id(),
                    ResourcePackStatusC2SPacket.Status.FAILED_DOWNLOAD));
                return false;
            }
        }

        return true;
    }

    /**
     * The 1.21.11 disconnect path normalises Text into DisconnectionInfo
     * before closing the channel; hook that single overload to avoid
     * double-posting for disconnect(Text).
     */
    @Inject(
        method = "disconnect(Lnet/minecraft/network/DisconnectionInfo;)V",
        at = @At("HEAD"))
    public void onDisconnectHook(DisconnectionInfo info, CallbackInfo ci)
    {
        if (this.isOpen())
        {
            Bus.EVENT_BUS.post(getDisconnect(info.reason()));
        }
    }

    @Inject(method = "exceptionCaught", at = @At("RETURN"))
    public void onExceptionCaught(ChannelHandlerContext p_exceptionCaught_1_, Throwable p_exceptionCaught_2_, CallbackInfo ci)
    {
        p_exceptionCaught_2_.printStackTrace();
        System.out.println("----------------------------------------------");
        Thread.dumpStack();
    }

}
