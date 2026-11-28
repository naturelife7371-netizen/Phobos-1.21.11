package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

import java.io.IOException;

public class C2SOpenInventory extends C2SPacket implements Globals {
    private boolean open;

    public C2SOpenInventory() {
        super(ProtocolIds.C2S_OPEN_INVENTORY);
    }

    public C2SOpenInventory(boolean open) {
        super(ProtocolIds.C2S_OPEN_INVENTORY);
        this.open = open;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        this.open = buf.readBoolean();
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        buf.writeBoolean(this.open);
    }

    @Override
    public void execute(ClientConnection networkManager) throws IOException {
        mc.execute(() -> {
            if (mc.player != null) {
                if (open) {
                    Earthhack.getLogger().info("Displaying Inventory!");
                    mc.setScreen(new InventoryScreen(mc.player));
                } else if (mc.currentScreen instanceof InventoryScreen
                    && ((InventoryScreen) mc.currentScreen).getScreenHandler()
                        == mc.player.playerScreenHandler) {
                    Earthhack.getLogger().info("Closing Inventory!");
                    mc.setScreen(null);
                }
            }
        });
    }

}
