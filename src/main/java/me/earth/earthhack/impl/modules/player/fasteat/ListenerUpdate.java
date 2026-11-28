package me.earth.earthhack.impl.modules.player.fasteat;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.player.fasteat.mode.FastEatMode;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

final class ListenerUpdate extends ModuleListener<FastEat, MotionUpdateEvent>
{
    public ListenerUpdate(FastEat module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (mc.player == null || mc.getNetworkHandler() == null)
        {
            return;
        }

        if (event.getStage() == Stage.PRE
                && module.mode.getValue() == FastEatMode.Update
                && module.isValid(mc.player.getActiveItem()))
        {
            Hand hand = mc.player.getActiveHand();
            //noinspection ConstantConditions
            if (hand == null) // this can happen!
            {
                hand = mc.player.getOffHandStack()
                                .equals(mc.player.getActiveItem())
                        ? Hand.OFF_HAND
                        : Hand.MAIN_HAND;
            }

            mc.player.networkHandler.sendPacket(
                    new PlayerInteractItemC2SPacket(hand,
                            PacketUtil.nextSequence(),
                            mc.player.getYaw(), mc.player.getPitch()));
        }
        else if (event.getStage() == Stage.POST
                && module.mode.getValue() == FastEatMode.Packet
                && module.isValid(mc.player.getActiveItem())
                && mc.player.getItemUseTimeLeft()
                    > module.speed.getValue() - 1
                && module.speed.getValue() < 25)
        {
            for (int i = 0; i < 32; i++)
            {
                PingBypass.sendToActualServer(
                        new PlayerMoveC2SPacket.PositionAndOnGround(
                                mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                                mc.player.isOnGround(), false));
            }

            PingBypass.sendToActualServer(new PlayerActionC2SPacket(
                    PlayerActionC2SPacket.Action.RELEASE_USE_ITEM,
                    BlockPos.ORIGIN,
                    Direction.DOWN,
                    PacketUtil.nextSequence()));

            mc.player.stopUsingItem();
        }
    }

}
