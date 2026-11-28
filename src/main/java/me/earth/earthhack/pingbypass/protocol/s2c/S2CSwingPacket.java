package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.minecraft.ArmUtil;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;

import java.io.IOException;

public class S2CSwingPacket extends S2CPacket implements Globals {
    private Hand hand;

    public S2CSwingPacket() {
        super(ProtocolIds.S2C_SWING);
    }

    public S2CSwingPacket(Hand hand) {
        super(ProtocolIds.S2C_SWING);
        this.hand = hand;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        hand = buf.readEnumConstant(Hand.class);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        buf.writeEnumConstant(hand);
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(() -> {
            if (mc.player != null && hand != null) {
                ArmUtil.swingArmNoPacket(hand);
            }
        });
    }

}
