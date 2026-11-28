package me.earth.earthhack.impl.modules.combat.autocrystal;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;

final class ListenerBlockChange extends ModuleListener<AutoCrystal,
        PacketEvent.Receive<BlockUpdateS2CPacket>>
{
    public ListenerBlockChange(AutoCrystal module)
    {
        super(module,
                PacketEvent.Receive.class,
                Integer.MIN_VALUE,
                BlockUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<BlockUpdateS2CPacket> event)
    {
        if ((module.multiThread.getValue() || module.mainThreadThreads.getValue())
                && module.blockChangeThread.getValue())
        {
            BlockUpdateS2CPacket packet = event.getPacket();
            if (packet.getState().getBlock() == Blocks.AIR
                    && mc.player != null
                    && mc.world != null
                    && mc.player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(packet.getPos())) < 40)
            {
                event.addPostEvent(() ->
                {
                    if (mc.world != null
                        && mc.player != null
                        && HelperUtil.validChange(packet.getPos(),
                                                  new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers())))
                    {
                        module.threadHelper.startThread();
                    }
                });
            }
        }
    }

}
