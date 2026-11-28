package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.util.IContainer;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import me.earth.earthhack.pingbypass.util.PbPacketUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;

import java.io.IOException;

public class S2CWindowClick extends S2CPacket implements Globals {
    private int windowId;
    private int slotId;
    private int mouseButton;
    private short actionNumber;
    private ItemStackHash clickedItem = ItemStackHash.EMPTY;
    private SlotActionType type;

    public S2CWindowClick() {
        super(ProtocolIds.S2C_WINDOW_CLICK);
    }

    public S2CWindowClick(ClickSlotC2SPacket packet) {
        super(ProtocolIds.S2C_WINDOW_CLICK);
        this.windowId = packet.syncId();
        this.slotId = packet.slot();
        this.mouseButton = packet.button();
        this.actionNumber = (short) packet.revision();
        this.clickedItem = packet.cursor();
        this.type = packet.actionType();
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        this.windowId = buf.readByte();
        this.slotId = buf.readShort();
        this.mouseButton = buf.readByte();
        this.actionNumber = buf.readShort();
        this.type = buf.readEnumConstant(SlotActionType.class);
        this.clickedItem = PbPacketUtil.readItemStackHash(buf);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        buf.writeByte(this.windowId);
        buf.writeShort(this.slotId);
        buf.writeByte(this.mouseButton);
        buf.writeShort(this.actionNumber);
        buf.writeEnumConstant(this.type);
        PbPacketUtil.writeItemStackHash(buf, this.clickedItem);
        //net.minecraftforge.common.util.PacketUtil.writeItemStackFromClientToServer(buf, this.clickedItem);
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(() -> {
            if (mc.player != null && mc.player.currentScreenHandler.syncId == windowId) {
                try {
                    ScreenHandler container = mc.player.currentScreenHandler;
                    ((IContainer) container).setTransactionID(actionNumber);
                    ItemStack previous = slotId >= 0 && slotId < container.slots.size()
                        ? container.getSlot(slotId).getStack().copy()
                        : ItemStack.EMPTY;
                    container.onSlotClick(slotId, mouseButton, type, mc.player);
                    if (!clickedItem.hashEquals(previous,
                                                component -> component.hashCode())) {
                        ChatUtil.sendMessage("<" + TextColor.DARK_RED + "PingBypass" + TextColor.WHITE + "> Inventory desync in slot " + slotId + "!");
                        //Earthhack.getLogger().warn("Inventory desync in slot: " + slotId + "!");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

}
