package me.earth.earthhack.impl.managers.minecraft;

import me.earth.earthhack.api.event.bus.EventListener;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.encryption.NetworkEncryptionUtils;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import java.security.PublicKey;

/**
 * This does NOT let you play without an account. It just makes it possible to join PingBypass servers from Intellij.
 */
public class DevEnvironmentAuth extends EventListener<PacketEvent.Receive<LoginHelloS2CPacket>> implements Globals {
    public static final boolean DEV_AUTH = Boolean.parseBoolean(System.getProperty("earthhack.dev.auth", "false"));
    private static final Logger LOGGER = LogManager.getLogger(DevEnvironmentAuth.class);

    public DevEnvironmentAuth() {
        super(PacketEvent.Receive.class, LoginHelloS2CPacket.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void invoke(PacketEvent.Receive<LoginHelloS2CPacket> event) {
        if (DEV_AUTH && event.getNetworkManager() != null) {
            event.setCancelled(true);
            LOGGER.info("Using DevEnvironmentAuth!");
            try {
                LoginHelloS2CPacket packetIn = event.getPacket();
                ClientConnection connection = event.getNetworkManager();
                final SecretKey secretKey = NetworkEncryptionUtils.generateSecretKey();
                PublicKey publicKey = packetIn.getPublicKey();
                Cipher decryptCipher = NetworkEncryptionUtils.cipherFromKey(
                    Cipher.DECRYPT_MODE, secretKey);
                Cipher encryptCipher = NetworkEncryptionUtils.cipherFromKey(
                    Cipher.ENCRYPT_MODE, secretKey);
                LoginKeyC2SPacket response = new LoginKeyC2SPacket(
                    secretKey, publicKey, packetIn.getNonce());
                connection.send(response, PacketCallbacks.always(
                    () -> connection.setupEncryption(decryptCipher, encryptCipher)));
            } catch (Exception e) {
                LOGGER.error("Failed to encrypt the dev login!", e);
            }
        }
    }

}
