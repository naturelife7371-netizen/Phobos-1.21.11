package me.earth.earthhack.pingbypass.util;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import me.earth.earthhack.impl.util.misc.ReflectionUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.message.FilterMask;
import net.minecraft.network.message.LastSeenMessageList;
import net.minecraft.network.message.MessageBody;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.network.message.MessageType;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.state.NetworkState;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.network.state.PlayStateFactories.PacketCodecModifierContext;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;
import net.minecraft.text.Text;
import net.minecraft.util.PlayerInput;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Conversions for the packet fields that changed in 1.21.11. */
public final class PbPacketUtil {
    private PbPacketUtil() {
    }

    public static DynamicRegistryManager registryManager() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() != null) {
            return client.getNetworkHandler().getRegistryManager();
        }

        if (client.world != null) {
            return client.world.getRegistryManager();
        }

        return DynamicRegistryManager.of(Registries.REGISTRIES);
    }

    public static ItemStack readItemStack(PacketByteBuf buf) {
        return ItemStack.PACKET_CODEC.decode(
            new RegistryByteBuf(buf, registryManager()));
    }

    public static void writeItemStack(PacketByteBuf buf, ItemStack stack) {
        ItemStack.PACKET_CODEC.encode(
            new RegistryByteBuf(buf, registryManager()), stack);
    }

    public static ItemStackHash readItemStackHash(PacketByteBuf buf) {
        return ItemStackHash.PACKET_CODEC.decode(
            new RegistryByteBuf(buf, registryManager()));
    }

    public static void writeItemStackHash(PacketByteBuf buf,
                                          ItemStackHash hash) {
        ItemStackHash.PACKET_CODEC.encode(
            new RegistryByteBuf(buf, registryManager()), hash);
    }

    public static PlayerInput toInput(float strafe, float forward,
                                       boolean jump, boolean sneak) {
        return new PlayerInput(forward > 0.0F, forward < 0.0F,
                               strafe < 0.0F, strafe > 0.0F,
                               jump, sneak, false);
    }

    public static PlayerInputC2SPacket toInputPacket(float strafe, float forward,
                                                     boolean jump, boolean sneak) {
        return new PlayerInputC2SPacket(toInput(strafe, forward, jump, sneak));
    }

    public static ItemStackHash hash(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return ItemStackHash.EMPTY;
        }

        return ItemStackHash.fromItemStack(stack, component -> component.hashCode());
    }

    public static Int2ObjectMap<ItemStackHash> emptyHashes() {
        return new Int2ObjectOpenHashMap<>();
    }

    public static ClickSlotC2SPacket clickSlot(int syncId, int slot, int button,
                                              SlotActionType action,
                                              ItemStack clicked, int revision) {
        return clickSlot(syncId, slot, button, action, hash(clicked), revision);
    }

    public static ClickSlotC2SPacket clickSlot(int syncId, int slot, int button,
                                              SlotActionType action,
                                              ItemStackHash cursor, int revision) {
        return new ClickSlotC2SPacket(syncId, revision, (short) slot, (byte) button,
                                      action, emptyHashes(), cursor);
    }

    /** 1.21.11 chat packets are records with signed-body fields instead of a Text constructor. */
    public static ChatMessageS2CPacket chatPacket(Text text) {
        String content = text.getString();
        return new ChatMessageS2CPacket(
            0,
            new UUID(0L, 0L),
            0,
            new MessageSignatureData(new byte[MessageSignatureData.SIZE]),
            new MessageBody.Serialized(content, Instant.now(), 0L,
                                       LastSeenMessageList.Indexed.EMPTY),
            null,
            FilterMask.PASS_THROUGH,
            MessageType.params(MessageType.CHAT, registryManager(), Text.literal("")));
    }

    /** PlayerListS2CPacket no longer exposes a mutable entry list; restore the legacy layout reflectively. */
    public static void setPlayerListEntries(PlayerListS2CPacket packet,
                                            List<PlayerListS2CPacket.Entry> entries) {
        try {
            java.lang.reflect.Field field = ReflectionUtil.getField(
                    PlayerListS2CPacket.class, "entries", "field_192705_b", "b");
            field.setAccessible(true);
            field.set(packet, entries);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Encodes a serverbound play packet with its VarInt id and payload. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void encodePlayC2SPacket(Packet<?> packet, PacketByteBuf buf) {
        PacketCodecModifierContext context =
            (PacketCodecModifierContext) () -> MinecraftClient.getInstance().player != null
                && MinecraftClient.getInstance().player.isCreative();
        NetworkState state = PlayStateFactories.C2S.bind(
            b -> new RegistryByteBuf(b, registryManager()), context);
        ((PacketCodec) state.codec()).encode(buf, packet);
    }
}
