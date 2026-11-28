package me.earth.earthhack.impl.modules.movement.noslowdown;

import me.earth.earthhack.impl.core.ducks.entity.IEntity;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.util.PlayerInput;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.util.math.Direction;

final class ListenerTick extends ModuleListener<NoSlowDown, TickEvent>
{
    public ListenerTick(NoSlowDown module)
    {
        super(module, TickEvent.class);
    }

    @Override
    public void invoke(TickEvent event)
    {
        Managers.NCP.setStrict(module.guiMove.getValue()
                                    && module.legit.getValue());
        if (event.isSafe()
                && module.legit.getValue()
                && module.items.getValue())
        {
            ItemStack stack = mc.player.getActiveItem();
            if (MovementUtil.isMoving()
                    && stack.contains(DataComponentTypes.FOOD)
                        || stack.getItem() instanceof BowItem
                        || stack.getItem() instanceof PotionItem)
            {
                mc.player.networkHandler.sendPacket(new PlayerActionC2SPacket(
                        PlayerActionC2SPacket.Action.ABORT_DESTROY_BLOCK,
                        mc.player.getBlockPos(),
                        Direction.DOWN));
            }
            if (!mc.player.isUsingItem()
                    && Managers.ACTION.isSprinting()
                    && module.sneakPacket.getValue())
            {
                // 1.21 has no STOP_SPRINTING action; replay the current input
                // with sprint disabled instead of clearing every key.
                PlayerInput input = mc.player.input.playerInput;
                mc.player.networkHandler.sendPacket(
                    new PlayerInputC2SPacket(new PlayerInput(
                            input.forward(), input.backward(),
                            input.left(), input.right(),
                            input.jump(), input.sneak(), false)));
            }

            if (((IEntity) mc.player).inWeb()
                    && !mc.player.isOnGround()
                    && module.useTimerWeb.getValue())
            {
                Managers.TIMER.setTimer(
                    module.timerSpeed.getValue().floatValue());
                module.usingTimer = true;
            } else if (module.usingTimer) {
                Managers.TIMER.reset();
                module.usingTimer = false;
            }
        }
    }

}
