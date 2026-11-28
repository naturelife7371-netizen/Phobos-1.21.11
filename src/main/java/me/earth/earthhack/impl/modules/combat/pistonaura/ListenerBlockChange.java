package me.earth.earthhack.impl.modules.combat.pistonaura;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Blocks;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;

final class ListenerBlockChange extends
            ModuleListener<PistonAura, PacketEvent.Receive<BlockUpdateS2CPacket>>
{
    public ListenerBlockChange(PistonAura module)
    {
        super(module, PacketEvent.Receive.class, BlockUpdateS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<BlockUpdateS2CPacket> event)
    {
        if (!module.change.getValue())
        {
            return;
        }

        mc.execute(() ->
        {
            if (module.current != null)
            {
                BlockUpdateS2CPacket packet = event.getPacket();
                if (module.checkUpdate(packet.getPos(),
                                       packet.getState(),
                                       module.current.getRedstonePos(),
                                       Blocks.REDSTONE_BLOCK,
                                       Blocks.REDSTONE_TORCH)
                        || module.checkUpdate(packet.getPos(),
                                              packet.getState(),
                                              module.current.getPistonPos(),
                                              Blocks.PISTON,
                                              Blocks.STICKY_PISTON))
                {
                    module.current.setValid(false);
                }
            }
        });
    }

}
