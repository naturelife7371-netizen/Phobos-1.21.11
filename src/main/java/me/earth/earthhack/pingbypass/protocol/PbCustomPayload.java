package me.earth.earthhack.pingbypass.protocol;

import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.BrandCustomPayload;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.PacketType;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Modern CustomPayload representation for the PingBypass protocol.
 *
 * <p>The legacy packets used a single "PingBypass" channel and wrote the
 * protocol id followed by the packet body into the channel buffer. This
 * payload keeps exactly that buffer layout.</p>
 */
public record PbCustomPayload(PacketByteBuf buffer) implements CustomPayload {
    private static final Logger LOGGER = LogManager.getLogger(PbCustomPayload.class);

    public static final CustomPayload.Id<PbCustomPayload> ID =
        new CustomPayload.Id<>(Identifier.of("earthhack", "pingbypass"));

    public static final PacketCodec<PacketByteBuf, PbCustomPayload> CODEC =
        CustomPayload.codecOf(
            (payload, buf) -> buf.writeBytes(payload.buffer().duplicate()),
            buf -> new PbCustomPayload(new PacketByteBuf(buf.readBytes(buf.readableBytes()))));

    public static final PacketType<CustomPayloadC2SPacket> C2S_TYPE =
        new CustomPayloadC2SPacket(new PbCustomPayload(
            new PacketByteBuf(Unpooled.buffer()))).getPacketType();

    public static final PacketType<CustomPayloadS2CPacket> S2C_TYPE =
        new CustomPayloadS2CPacket(new PbCustomPayload(
            new PacketByteBuf(Unpooled.buffer()))).getPacketType();

    static {
        // Fabric throws IllegalArgumentException when a channel is registered
        // twice (for example after a classloader reload). Keep the codec that
        // is already installed instead of failing class initialization.
        registerSafely(() -> PayloadTypeRegistry.playC2S().register(ID, CODEC),
                       "PingBypass (client -> server)");
        registerSafely(() -> PayloadTypeRegistry.playS2C().register(ID, CODEC),
                       "PingBypass (server -> client)");
        registerSafely(() -> PayloadTypeRegistry.playS2C().register(
                           EnablePayload.ID, EnablePayload.CODEC),
                       "PingBypass|Enable (server -> client)");
    }

    private static void registerSafely(Runnable registration, String channel) {
        try {
            registration.run();
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Custom payload {} is already registered; " +
                            "keeping the existing codec.", channel);
        }
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    /** Payload for the legacy "PingBypass|Enable" channel. */
    public record EnablePayload(PacketByteBuf buffer) implements CustomPayload {
        public static final CustomPayload.Id<EnablePayload> ID =
            new CustomPayload.Id<>(Identifier.of("earthhack", "pingbypass_enable"));

        public static final PacketCodec<PacketByteBuf, EnablePayload> CODEC =
            CustomPayload.codecOf(
                (payload, buf) -> buf.writeBytes(payload.buffer().duplicate()),
                buf -> new EnablePayload(new PacketByteBuf(buf.readBytes(buf.readableBytes()))));

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    /** @return a packet for the legacy "PingBypass|Enable" channel. */
    public static CustomPayloadS2CPacket createEnablePacket() {
        return new CustomPayloadS2CPacket(new EnablePayload(
            new PacketByteBuf(Unpooled.buffer())));
    }

    /** @return a packet for the legacy "MC|Brand" channel. */
    public static CustomPayloadS2CPacket createBrandPacket(String brand) {
        return new CustomPayloadS2CPacket(new BrandCustomPayload(brand));
    }

    /** @return the channel name used by the legacy custom payload packets. */
    public static String getChannelName(CustomPayload payload) {
        if (payload instanceof PbCustomPayload) {
            return "PingBypass";
        }

        if (payload instanceof EnablePayload) {
            return "PingBypass|Enable";
        }

        if (payload instanceof BrandCustomPayload) {
            return "MC|Brand";
        }

        return payload.getId().id().toString();
    }

    public static String getChannelName(CustomPayloadC2SPacket packet) {
        return getChannelName(packet.payload());
    }

    public static String getChannelName(CustomPayloadS2CPacket packet) {
        return getChannelName(packet.payload());
    }

    /** @return the legacy buffer carried by a custom payload packet. */
    public static PacketByteBuf getBuffer(CustomPayload payload) {
        if (payload instanceof PbCustomPayload pb) {
            return pb.buffer();
        }

        if (payload instanceof EnablePayload enable) {
            return enable.buffer();
        }

        PacketByteBuf buffer = new PacketByteBuf(Unpooled.buffer());
        if (payload instanceof BrandCustomPayload brand) {
            buffer.writeString(brand.brand());
        }

        return buffer;
    }

    public static PacketByteBuf getBuffer(CustomPayloadC2SPacket packet) {
        return getBuffer(packet.payload());
    }

    public static PacketByteBuf getBuffer(CustomPayloadS2CPacket packet) {
        return getBuffer(packet.payload());
    }
}
