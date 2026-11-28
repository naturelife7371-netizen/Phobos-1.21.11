package me.earth.earthhack.pingbypass.protocol.s2c;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.core.ducks.network.INetHandlerPlayClient;
import me.earth.earthhack.impl.core.ducks.network.IPlayerControllerMP;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayer;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.media.Media;
import me.earth.earthhack.impl.modules.client.pingbypass.PingBypassModule;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

import java.io.IOException;
import java.util.UUID;

public class S2CGameProfile extends S2CPacket implements Globals {
    private static final ModuleCache<PingBypassModule> MODULE =
        Caches.getModule(PingBypassModule.class);
    private static final ModuleCache<Media> MEDIA =
        Caches.getModule(Media.class);

    private GameProfile profile;

    public S2CGameProfile() {
        super(ProtocolIds.S2C_GAME_PROFILE);
    }

    public S2CGameProfile(PlayerEntity player) {
        super(ProtocolIds.S2C_GAME_PROFILE);
        this.profile = new GameProfile(player.getUuid(),
                                       player.getName().getString());
    }

    public S2CGameProfile(GameProfile profileIn) {
        super(ProtocolIds.S2C_GAME_PROFILE);
        this.profile = profileIn;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        String s = buf.readString(36);
        String s1 = buf.readString(16);
        UUID uuid = s.length() > 0 ? UUID.fromString(s) : null;
        this.profile = new GameProfile(uuid, s1);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        UUID uuid = this.profile.id();
        buf.writeString(uuid == null ? "" : uuid.toString());
        buf.writeString(this.profile.name());
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(() -> {
            Earthhack.getLogger().info(
                "Received PingBypass GameProfile: " + profile);
            if (networkManager.getPacketListener() instanceof INetHandlerPlayClient) {
                ((INetHandlerPlayClient) networkManager.getPacketListener())
                    .setGameProfile(this.profile);
            }

            if (mc.interactionManager != null) {
                ((INetHandlerPlayClient) ((IPlayerControllerMP)
                    mc.interactionManager).getConnection())
                    .setGameProfile(this.profile);
            }

            if (mc.player != null) {
                ((IEntityPlayer) mc.player).setGameProfile(this.profile);
                ((INetHandlerPlayClient) mc.player.networkHandler)
                    .setGameProfile(this.profile);
            }

            MODULE.get().setServerName(this.profile.name());
            MEDIA.computeIfPresent(media -> media.setPingBypassName(
                this.profile.name()));
        });
    }

}
