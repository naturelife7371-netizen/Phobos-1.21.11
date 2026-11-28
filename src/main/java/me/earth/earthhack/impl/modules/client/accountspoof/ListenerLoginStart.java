package me.earth.earthhack.impl.modules.client.accountspoof;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;

import java.util.UUID;

/**
 * 1.21.11 packets are immutable records, so the legacy approach of reflecting
 * into the fields of an already-created LoginHelloC2SPacket can neither resolve
 * the obfuscated field names in production nor write final fields. The packet
 * is replaced with a spoofed copy at the send boundary instead.
 */
public final class ListenerLoginStart
{
    private static final ModuleCache<AccountSpoof> ACCOUNT_SPOOF =
            Caches.getModule(AccountSpoof.class);

    private ListenerLoginStart()
    {
    }

    public static Packet<?> spoof(Packet<?> packet)
    {
        if (!(packet instanceof LoginHelloC2SPacket))
        {
            return packet;
        }

        AccountSpoof module = ACCOUNT_SPOOF.get();
        if (module == null || !module.isEnabled())
        {
            return packet;
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.isInSingleplayer() && !module.spoofSP.getValue())
        {
            return packet;
        }

        UUID uuid;
        try
        {
            uuid = UUID.fromString(module.uuid.getValue());
        }
        catch (IllegalArgumentException e)
        {
            ChatUtil.sendMessageScheduled(
                    TextColor.RED + "Bad UUID for AccountSpoof: " + e.getMessage());
            uuid = UUID.randomUUID();
        }

        return new LoginHelloC2SPacket(module.accountName.getValue(), uuid);
    }
}
