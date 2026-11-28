package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;

/**
 * Since we don't send {@link ScreenHandlerSlotUpdateS2CPacket} to the client this
 * allows us to still inform the client about ConfirmTransactions.
 */
public class S2CConfirmTransaction extends S2CPacket implements Globals {
    private int windowId;
    private short actionNumber;
    private boolean accepted;

    public S2CConfirmTransaction() {
        super(ProtocolIds.S2C_CONFIRM_TRANSACTION);
    }

    public S2CConfirmTransaction(ScreenHandlerSlotUpdateS2CPacket packet) {
        super(ProtocolIds.S2C_CONFIRM_TRANSACTION);
        this.windowId = packet.getSyncId();
        this.actionNumber = (short) packet.getRevision();
        this.accepted = true;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) {
        this.windowId = buf.readUnsignedByte();
        this.actionNumber = buf.readShort();
        this.accepted = buf.readBoolean();
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) {
        buf.writeByte(this.windowId);
        buf.writeShort(this.actionNumber);
        buf.writeBoolean(this.accepted);
    }

    public int getWindowId() {
        return windowId;
    }

    public short getActionNumber() {
        return actionNumber;
    }

    public boolean wasAccepted() {
        return accepted;
    }

}
