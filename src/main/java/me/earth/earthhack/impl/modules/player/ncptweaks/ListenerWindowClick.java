package me.earth.earthhack.impl.modules.player.ncptweaks;

import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayerSP;
import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.item.consume.UseAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;

final class ListenerWindowClick extends
        ModuleListener<NCPTweaks, PacketEvent.Send<ClickSlotC2SPacket>>
{
    private final StopWatch timer = new StopWatch();

    public ListenerWindowClick(NCPTweaks module)
    {
        super(module, PacketEvent.Send.class, -1001, ClickSlotC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<ClickSlotC2SPacket> event)
    {
        if (module.eating.getValue() && isEating())
        {
            Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
                mc.interactionManager.stopUsingItem(mc.player));
        }

        if (module.moving.getValue())
        {
            if (module.packet.getValue()
                    && timer.passed(module.delay.getValue()))
            {
                float yaw = ((IEntityPlayerSP) mc.player).getLastReportedYaw();
                PacketUtil.doRotation(
                        (float) (yaw + 0.0004),
                        ((IEntityPlayerSP) mc.player).getLastReportedPitch(),
                        mc.player.isOnGround());
                timer.reset();
            }

            mc.player.setVelocity(0, 0, 0);
        }

        if (module.resetNCP.getValue())
        {
            Managers.NCP.reset();
        }
    }

    private boolean isEating()
    {
        ItemStack stack = mc.player.getActiveItem();
        if (mc.player.isUsingItem() && !stack.isEmpty())
        {
            Item item = stack.getItem();
            if (stack.getUseAction() != UseAction.EAT)
            {
                return false;
            }
            else
            {
                return stack.getMaxUseTime(mc.player)
                            - mc.player.getItemUseTimeLeft() >= 5;
            }
        }
        else
        {
            return false;
        }
    }
    
}
