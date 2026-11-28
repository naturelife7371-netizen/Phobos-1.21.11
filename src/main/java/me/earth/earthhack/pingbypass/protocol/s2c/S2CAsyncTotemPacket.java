package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import net.minecraft.item.ItemStack;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

import java.io.IOException;

/**
 * Prevents Offhand - Async totem from being marked as desync.
 */
public class S2CAsyncTotemPacket extends S2CPacket implements Globals {
    private int slot;

    public S2CAsyncTotemPacket() {
        super(ProtocolIds.S2C_ASYNC_TOTEM);
    }

    public S2CAsyncTotemPacket(int slot) {
        super(ProtocolIds.S2C_ASYNC_TOTEM);
        this.slot = slot;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        this.slot = buf.readVarInt();
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        buf.writeVarInt(this.slot);
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(Locks.wrap(
            Locks.WINDOW_CLICK_LOCK,
            () -> InventoryUtil.put(slot, ItemStack.EMPTY)));
    }

}
