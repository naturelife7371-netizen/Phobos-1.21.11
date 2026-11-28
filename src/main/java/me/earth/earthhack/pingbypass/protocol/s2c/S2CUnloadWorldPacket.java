package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.network.INetHandlerPlayClient;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;

public class S2CUnloadWorldPacket extends S2CPacket implements Globals {
    private String message;

    public S2CUnloadWorldPacket() {
        super(ProtocolIds.S2C_UNLOAD_WORLD);
    }

    public S2CUnloadWorldPacket(String message) {
        super(ProtocolIds.S2C_UNLOAD_WORLD);
        this.message = message;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        this.message = buf.readString(Short.MAX_VALUE);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        buf.writeString(message);
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(() -> {
            PacketListener netHandler = networkManager.getPacketListener();
            if (netHandler instanceof INetHandlerPlayClient) {
                ((INetHandlerPlayClient) netHandler).setDoneLoadingTerrain(false);
            }

            PingBypass.UNLOADED_TICK_SERVICE.setNetworkManager(networkManager);
            mc.joinWorld(null);
            mc.setScreen(new GuiConnectingUnloadWorld(networkManager,
                                                              message));
        });
    }

    private static final class GuiConnectingUnloadWorld extends Screen {
        private final StopWatch timer = new StopWatch().reset();
        private final ClientConnection networkManager;
        private final String message;

        private GuiConnectingUnloadWorld(
            ClientConnection networkManager, String message) {
            super(Text.literal(message));
            this.networkManager = networkManager;
            this.message = message;
        }

        @Override
        protected void init() {
            this.addDrawableChild(ButtonWidget
                .builder(Text.literal("Disconnect"), button -> {
                    networkManager.disconnect(
                        Text.literal("PingBypass connection aborted!"));
                    mc.setScreen(
                        new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()),
                            Text.translatable("connect.failed"),
                            Text.literal("PingBypass connection aborted!")));
                })
                .dimensions(this.width / 2 - 100,
                    Math.min(this.height / 2 + this.textRenderer.fontHeight / 2
                                 + this.textRenderer.fontHeight, this.height - 30),
                    200, 20)
                .build());
        }

        @Override
        public boolean keyPressed(KeyInput input) {
            if (input.getKeycode() == GLFW.GLFW_KEY_ESCAPE) {
                networkManager.disconnect(
                    Text.literal("PingBypass connection aborted!"));
                mc.setScreen(
                    new DisconnectedScreen(new MultiplayerScreen(new TitleScreen()),
                        Text.translatable("connect.failed"),
                        Text.literal("PingBypass connection aborted!")));
                return true;
            }

            return super.keyPressed(input);
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float partialTicks) {
            if (timer.passed(30_000)) {
                networkManager.disconnect(
                    Text.literal("PingBypass timed out!"));
            }

            // Screen.render() already renders the background in 1.21.11.
            context.drawCenteredTextWithShadow(
                this.textRenderer, message, this.width / 2,
                this.height / 2 - 50, 16777215);
            super.render(context, mouseX, mouseY, partialTicks);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }

}
