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
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;

import java.util.Set;

final class ListenerChange extends
        ModuleListener<Nuker, PacketEvent.Receive<BlockUpdateS2CPacket>>
{
    public ListenerChange(Nuker module)
    {
        super(module, PacketEvent.Receive.class, 11, BlockUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<BlockUpdateS2CPacket> event)
    {
        if (module.instant.getValue()
                && module.rotate.getValue() != Rotate.Normal)
        {
            BlockUpdateS2CPacket packet = event.getPacket();
            Set<Block> blocks = module.getBlocks();

            if (blocks.isEmpty())
            {
                return;
            }

            if (blocks.contains(packet.getState().getBlock())
                    && BlockUtil
                        .getDistanceSqDigging(packet.getPos())
                            <= MathUtil.square(module.range.getValue()))
            {
                mc.execute(() ->
                {
                    if (mc.player.getActiveItem()
                            .contains(net.minecraft.component.DataComponentTypes.FOOD))
                    {
                        return;
                    }

                    BlockPos pos = packet.getPos();
                    int slot = MineUtil.findBestTool(pos);

                    if (slot != -1)
                    {
                        Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
                        {
                            int lastSlot = mc.player.getInventory().getSelectedSlot();
                            module.timer.reset();
                            InventoryUtil.switchTo(slot);
                            module.attack(pos);
                            InventoryUtil.switchTo(lastSlot);
                        });
                    }
                });
            }
        }
    }

}
