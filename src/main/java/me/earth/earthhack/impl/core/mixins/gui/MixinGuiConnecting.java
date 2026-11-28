package me.earth.earthhack.impl.core.mixins.gui;

import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.nethandler.PbNetHandler;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CActualServerPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.state.PlayStateFactories;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public abstract class MixinGuiConnecting {
    @ModifyVariable(
        method = "connect",
        at = @At("HEAD"),
        argsOnly = true)
    private static ServerInfo initHook(ServerInfo info,
                                       Screen parent,
                                       MinecraftClient mc,
                                       ServerAddress address,
                                       ServerInfo serverInfo,
                                       boolean quickPlay,
                                       CookieStorage cookies)
    {
        if (PingBypass.isServer())
        {
            String host = address.getAddress();
            return new ServerInfo(host, host, ServerInfo.ServerType.OTHER);
        }

        return info;
    }

    @Inject(method = "connect", at = @At("HEAD"))
    private static void connectHook(Screen parent,
                                    MinecraftClient mc,
                                    ServerAddress address,
                                    ServerInfo info,
                                    boolean quickPlay,
                                    CookieStorage cookies,
                                    CallbackInfo ci)
    {
        ClientConnection manager;
        if (PingBypass.isServer()
            && PingBypass.isConnected()
            && (manager = PingBypass.getNetworkManager()) != null)
        {
            manager.send(new S2CActualServerPacket(address.getAddress()));
            manager.transitionInbound(
                PlayStateFactories.C2S.bind(
                    RegistryByteBuf.makeFactory(
                        DynamicRegistryManager.of(Registries.REGISTRIES)),
                    () -> false),
                new PbNetHandler(manager));
        }
    }

}
