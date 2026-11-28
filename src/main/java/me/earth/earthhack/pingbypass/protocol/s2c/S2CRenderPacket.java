package me.earth.earthhack.pingbypass.protocol.s2c;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.render.ColorUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.protocol.S2CPacket;
import me.earth.earthhack.pingbypass.util.PacketBufferUtil;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

import java.awt.*;
import java.io.IOException;

public class S2CRenderPacket extends S2CPacket implements Globals {
    private Box bb;
    private Color outLine;
    private Color color;

    public S2CRenderPacket() {
        super(ProtocolIds.S2C_RENDER);
    }

    public S2CRenderPacket(BlockPos pos, Color outline, Color color) {
        this(new Box(pos), outline, color);
    }

    public S2CRenderPacket(Box bb, Color outline, Color color) {
        super(ProtocolIds.S2C_RENDER);
        this.bb = bb;
        this.outLine = outline;
        this.color = color;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        bb = PacketBufferUtil.readBB(buf);
        outLine = ColorUtil.fromARGB(buf.readVarInt());
        color = ColorUtil.fromARGB(buf.readVarInt());
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        PacketBufferUtil.writeBB(bb, buf);
        buf.writeVarInt(ColorUtil.toARGB(outLine));
        buf.writeVarInt(ColorUtil.toARGB(color));
    }

    @Override
    public void execute(ClientConnection networkManager) {
        mc.execute(() -> PingBypass.RENDER.addRender(this));
    }

    public Box getBb() {
        return bb;
    }

    public Color getOutLine() {
        return outLine;
    }

    public Color getColor() {
        return color;
    }

}
