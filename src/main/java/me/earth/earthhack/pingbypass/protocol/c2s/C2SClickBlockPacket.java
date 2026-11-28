package me.earth.earthhack.pingbypass.protocol.c2s;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.event.events.misc.ClickBlockEvent;
import me.earth.earthhack.pingbypass.protocol.C2SPacket;
import me.earth.earthhack.pingbypass.protocol.ProtocolIds;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

import java.io.IOException;

public class C2SClickBlockPacket extends C2SPacket implements Globals {
    private BlockPos pos;
    private Direction facing;

    public C2SClickBlockPacket() {
        super(ProtocolIds.C2S_CLICK_BLOCK);
    }

    public C2SClickBlockPacket(BlockPos pos, Direction facing) {
        super(ProtocolIds.C2S_CLICK_BLOCK);
        this.pos = pos;
        this.facing = facing;
    }

    @Override
    public void readInnerBuffer(PacketByteBuf buf) throws IOException {
        this.pos = buf.readBlockPos();
        this.facing = buf.readEnumConstant(Direction.class);
    }

    @Override
    public void writeInnerBuffer(PacketByteBuf buf) throws IOException {
        buf.writeBlockPos(pos);
        buf.writeEnumConstant(facing);
    }

    @Override
    public void execute(ClientConnection networkManager) throws IOException {
        mc.execute(() -> {
            if (mc.player != null && mc.interactionManager != null) {
                Bus.EVENT_BUS.post(new ClickBlockEvent(pos, facing));
            }
        });
    }

}
