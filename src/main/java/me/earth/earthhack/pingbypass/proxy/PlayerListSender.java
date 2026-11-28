package me.earth.earthhack.pingbypass.proxy;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.misc.ReflectionUtil;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

public class PlayerListSender implements Globals {
    public static void sendPlayerListData(ClientConnection manager, ClientPlayNetworkHandler client) {
        for (PlayerListEntry playerInfo : client.getPlayerList()) {
            PlayerListS2CPacket packet = new PlayerListS2CPacket(
                EnumSet.of(PlayerListS2CPacket.Action.ADD_PLAYER),
                Collections.emptyList());

            GameProfile profile = playerInfo.getProfile();
            PlayerListS2CPacket.Entry data = new PlayerListS2CPacket.Entry(
                profile.id(), profile, true, playerInfo.getLatency(),
                playerInfo.getGameMode(), playerInfo.getDisplayName(),
                playerInfo.shouldShowHat(), playerInfo.getListOrder(), null);

            try {
                Field entries = ReflectionUtil.getField(
                    PlayerListS2CPacket.class, "entries", "field_192705_b", "b");
                entries.setAccessible(true);
                List<PlayerListS2CPacket.Entry> list = new ArrayList<>();
                list.add(data);
                entries.set(packet, list);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new IllegalStateException(e);
            }

            manager.send(packet);
        }
    }

}
