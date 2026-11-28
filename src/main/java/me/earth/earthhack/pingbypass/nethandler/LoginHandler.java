package me.earth.earthhack.pingbypass.nethandler;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelFutureListener;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.network.IC00Handshake;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CPasswordPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.network.NetworkPhase;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.listener.ServerLoginPacketListener;
import net.minecraft.network.encryption.NetworkEncryptionException;
import net.minecraft.network.encryption.NetworkEncryptionUtils;
import net.minecraft.network.packet.c2s.login.EnterConfigurationC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginQueryResponseC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginCompressionS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.client.session.Session;
import net.minecraft.registry.Registries;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;

public class LoginHandler extends BaseNetHandler
    implements ServerLoginPacketListener, Globals, IPbNetHandler
{
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private final byte[] verifyToken = new byte[4];
    private LoginHandler.LoginState currentLoginState = LoginHandler.LoginState.HELLO;
    private GameProfile loginGameProfile;
    // only present if we are supposed to join the server
    private final IC00Handshake handshake;

    public LoginHandler(ClientConnection networkManagerIn, IC00Handshake handshake)
    {
        super(networkManagerIn, 60_000);
        RANDOM.nextBytes(this.verifyToken);
        this.handshake = handshake;
    }

    @Override
    public NetworkPhase getPhase()
    {
        return NetworkPhase.LOGIN;
    }

    public void update()
    {
        if (this.currentLoginState == LoginHandler.LoginState.READY_TO_ACCEPT)
        {
            this.tryAcceptPlayer();
        }

        super.update();
    }

    @Override
    public void onDisconnected(DisconnectionInfo info)
    {
        LOGGER.info("{} lost connection: {}", this.getConnectionInfo(), info.reason().getString());
        this.currentLoginState = LoginState.HELLO;
        this.loginGameProfile = null;
        PingBypass.setConnected(false);
        PingBypass.setStay(false);
    }

    @Override
    public void onHello(LoginHelloC2SPacket packetIn)
    {
        validate(this.currentLoginState == LoginHandler.LoginState.HELLO, "Unexpected hello packet");
        if (packetIn.profileId() == null || packetIn.name() == null || packetIn.name().isEmpty()) {
            this.disconnect(Text.literal("Invalid login profile!"));
            return;
        }

        this.loginGameProfile = new GameProfile(packetIn.profileId(), packetIn.name());

        this.currentLoginState = LoginHandler.LoginState.KEY;
        this.networkManager.send(new LoginHelloS2CPacket("",
            PingBypass.KEY_PAIR.getPublic().getEncoded(), this.verifyToken, false));
    }

    @Override
    public void onKey(LoginKeyC2SPacket packetIn)
    {
        validate(this.currentLoginState == LoginHandler.LoginState.KEY, "Unexpected key packet");
        PrivateKey privatekey = PingBypass.KEY_PAIR.getPrivate();

        if (!packetIn.verifySignedNonce(this.verifyToken, privatekey))
        {
            throw new IllegalStateException("Invalid nonce!");
        }
        else
        {
            try {
                SecretKey secretKey = packetIn.decryptSecretKey(privatekey);
                this.currentLoginState = LoginState.READY_TO_ACCEPT;
                Cipher decipher = NetworkEncryptionUtils.cipherFromKey(2, secretKey);
                Cipher encipher = NetworkEncryptionUtils.cipherFromKey(1, secretKey);
                this.networkManager.setupEncryption(decipher, encipher);
            } catch (NetworkEncryptionException e) {
                throw new IllegalStateException("Protocol error", e);
            }
        }
    }

    @Override
    public void onQueryResponse(LoginQueryResponseC2SPacket packetIn)
    {
        this.handle(packetIn);
    }

    @Override
    public void onEnterConfiguration(EnterConfigurationC2SPacket packetIn)
    {
        this.handle(packetIn);
    }

    @Override
    public String getConnectionInfo()
    {
        return this.loginGameProfile != null ? this.loginGameProfile + " (" + this.networkManager.getAddress() + ")" : String.valueOf(this.networkManager.getAddress());
    }

    @SuppressWarnings("unchecked")
    public void tryAcceptPlayer()
    {
        if (this.loginGameProfile == null) {
            this.disconnect(Text.literal("Missing login profile!"));
            return;
        }

        if (this.loginGameProfile.name() == null
            || this.loginGameProfile.name().isEmpty()
            || this.loginGameProfile.id() == null)
        {
            this.loginGameProfile = this.getOfflineProfile(this.loginGameProfile);
        }

        this.currentLoginState = LoginHandler.LoginState.ACCEPTED;
        int threshold = PingBypass.CONFIG.getCompressionThreshold();
        if (threshold >= 0 && !this.networkManager.isLocal())
        {
            this.networkManager.send(new LoginCompressionS2CPacket(threshold),
                                           (ChannelFutureListener) op -> LoginHandler.this.networkManager.setCompressionThreshold(threshold, true));
        }

        ClientPlayerEntity player = mc.player;
        if (player != null) {
            this.networkManager.send(new LoginSuccessS2CPacket(
                new GameProfile(player.getUuid(), player.getName().getString())));
        } else {
            Session session = mc.getSession();
            if (session != null && session.getUuidOrNull() != null
                && session.getUsername() != null && !session.getUsername().isEmpty()) {
                this.networkManager.send(new LoginSuccessS2CPacket(
                    new GameProfile(session.getUuidOrNull(), session.getUsername())));
            } else {
                // authlib 7 rejects null profile fields, never pass them on.
                this.networkManager.send(new LoginSuccessS2CPacket(this.loginGameProfile));
            }
        }

        this.networkManager.send(PbCustomPayload.createEnablePacket());

        this.networkManager.transitionOutbound(PlayStateFactories.S2C.bind(
            RegistryByteBuf.makeFactory(DynamicRegistryManager.of(Registries.REGISTRIES))));

        if (PingBypass.CONFIG.noPassword()) {
            PbNetHandler.onLogin(networkManager, handshake);
        } else {
            networkManager.transitionInbound(
                PlayStateFactories.C2S.bind(
                    RegistryByteBuf.makeFactory(DynamicRegistryManager.of(Registries.REGISTRIES)),
                    () -> false),
                new PasswordHandler(networkManager, handshake));
            networkManager.send(new S2CPasswordPacket());
        }
    }

    private static void validate(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    protected GameProfile getOfflineProfile(GameProfile original)
    {
        String name = original != null && original.name() != null
            ? original.name() : "PingBypass";
        UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        return new GameProfile(uuid, name);
    }

    enum LoginState
    {
        HELLO,
        KEY,
        READY_TO_ACCEPT,
        AWAITING_PASSWORD,
        ACCEPTED,
    }

}
