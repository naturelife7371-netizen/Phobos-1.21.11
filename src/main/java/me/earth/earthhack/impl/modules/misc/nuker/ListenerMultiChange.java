package me.earth.earthhack.impl.modules.misc.nuker;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.helpers.blocks.modes.Rotate;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.mine.MineUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.block.Block;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;

import java.util.HashSet;
import java.util.Set;

final class ListenerMultiChange extends
        ModuleListener<Nuker, PacketEvent.Receive<ChunkDeltaUpdateS2CPacket>>
{
    public ListenerMultiChange(Nuker module)
    {
        super(module, PacketEvent.Receive.class, ChunkDeltaUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChunkDeltaUpdateS2CPacket> event)
    {
        if (module.instant.getValue()
                && module.rotate.getValue() != Rotate.Normal)
        {
            ChunkDeltaUpdateS2CPacket packet = event.getPacket();
            Set<BlockPos> toAttack = new HashSet<>();
            Set<Block> blocks = module.getBlocks();

            if (blocks.isEmpty())
            {
                return;
            }

            packet.visitUpdates((pos, state) ->
            {
                if (blocks.contains(state.getBlock())
                        && BlockUtil
                            .getDistanceSqDigging(mc.player, pos)
                                <= MathUtil.square(module.range.getValue()))
                {
                    toAttack.add(pos);
                }
            });

            if (!toAttack.isEmpty())
            {
                mc.execute(() ->
                {
                    if (mc.player.getActiveItem()
                            .contains(net.minecraft.component.DataComponentTypes.FOOD))
                    {
                        return;
                    }
                    //noinspection OptionalGetWithoutIsPresent
                    BlockPos pos = toAttack.stream().findFirst().get();
                    int slot = MineUtil.findBestTool(pos);

                    if (slot != -1)
                    {
                        Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
                        {
                            int lastSlot = mc.player.getInventory().getSelectedSlot();
                            InventoryUtil.switchTo(slot);
                            for (BlockPos p : toAttack)
                            {
                                module.attack(p);
                            }
                            InventoryUtil.switchTo(lastSlot);
                        });
                    }
                });
            }
        }
    }

}
