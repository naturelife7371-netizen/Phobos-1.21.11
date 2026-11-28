package me.earth.earthhack.impl.modules.combat.autotrap;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.MathUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;

import java.util.Arrays;

final class ListenerMultiBlockChange extends ModuleListener<AutoTrap, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>> {
    public ListenerMultiBlockChange(AutoTrap module) {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event) {
        event.getPacket().visitUpdates((pos, state) -> module.blackList.remove(pos));

        ClientPlayerEntity player = mc.player;
        if (player != null
            && module.instant.getValue()
            && hasInstantChange(event, player)) {
            module.runInstantTick(event);
        }
    }

    private boolean hasInstantChange(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event,
                                     ClientPlayerEntity player) {
        boolean[] found = { false };
        event.getPacket().visitUpdates((pos, state) ->
        {
            if (!found[0]
                && state.getBlock() == Blocks.AIR
                && module.instantRotationCheck(pos)
                && player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos))
                    < MathUtil.square(module.range.getValue())) {
                found[0] = true;
            }
        });
        return found[0];
    }

}
