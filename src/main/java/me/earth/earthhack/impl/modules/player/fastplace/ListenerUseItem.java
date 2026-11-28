package me.earth.earthhack.impl.modules.player.fastplace;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

final class ListenerUseItem extends
        ModuleListener<FastPlace, PacketEvent.Send<PlayerInteractItemC2SPacket>>
{
    private boolean sending;

    public ListenerUseItem(FastPlace module)
    {
        super(module, PacketEvent.Send.class, PlayerInteractItemC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<PlayerInteractItemC2SPacket> event)
    {
        if (!module.doubleEat.getValue()
            || sending
            || event.isCancelled()
            || !(mc.player.getStackInHand(event.getPacket().getHand())
                          .contains(net.minecraft.component.DataComponentTypes.FOOD)))
        {
            return;
        }

        sending = true;
        mc.player.networkHandler.sendPacket(
                new PlayerInteractItemC2SPacket(event.getPacket().getHand(),
                        event.getPacket().getSequence(),
                        event.getPacket().getYaw(),
                        event.getPacket().getPitch()));
        sending = false;
        int sequence = event.getPacket().getSequence();
        if (sequence == 0)
        {
            sequence = PacketUtil.nextSequence();
        }

        PingBypass.sendToActualServer(
                new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.RELEASE_USE_ITEM,
                        BlockPos.ORIGIN,
                        Direction.DOWN,
                        sequence));
    }

}
