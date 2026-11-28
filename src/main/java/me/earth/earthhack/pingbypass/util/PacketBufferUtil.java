package me.earth.earthhack.pingbypass.util;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.Box;

public class PacketBufferUtil {
    public static Box readBB(PacketByteBuf buf) {
        double minX = buf.readDouble();
        double minY = buf.readDouble();
        double minZ = buf.readDouble();
        double maxX = buf.readDouble();
        double maxY = buf.readDouble();
        double maxZ = buf.readDouble();
        return new Box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static void writeBB(Box bb, PacketByteBuf buf) {
        buf.writeDouble(bb.minX);
        buf.writeDouble(bb.minY);
        buf.writeDouble(bb.minZ);
        buf.writeDouble(bb.maxX);
        buf.writeDouble(bb.maxY);
        buf.writeDouble(bb.maxZ);
    }

}
