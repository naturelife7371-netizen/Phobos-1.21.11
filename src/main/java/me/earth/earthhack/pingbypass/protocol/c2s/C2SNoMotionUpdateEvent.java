package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.client.pbteleport.PbTeleport;
import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import me.earth.earthhack.pingbypass.util.MotionUpdateHelper;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;

public class C2SNoMotionUpdateEvent extends C2SPacket implements Globals {
    public C2SNoMotionUpdateEvent() {
        super(ProtocolIds.C2S_NO_MOTION_UPDATE);
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buffer) {

    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buffer) {

    }

    @Override
    public void execute(ClientConnection networkManager) {
        if (PbTeleport.isBlocking()) {
            if (PbTeleport.shouldPerformMotionUpdate()) {
                MotionUpdateHelper.makeMotionUpdate(
                    PbTeleport.shouldSpoofRotations());
            }

            return;
        }

        mc.execute(() -> {
            if (mc.player != null) {
                double x = mc.player.getX();
                double y = mc.player.getY();
                double z = mc.player.getZ();
                float yaw = mc.player.getYaw();
                float pit = mc.player.getPitch();
                boolean onGround = mc.player.isOnGround();
                MotionUpdateHelper.makeMotionUpdate(
                    x, y, z, yaw, pit, onGround, true);
            }
        });
    }

}
