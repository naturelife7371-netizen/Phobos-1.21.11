package me.earth.earthhack.impl.modules.movement.fakefly;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.network.PacketUtil;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;

final class ListenerMotion extends ModuleListener<FakeFly, MotionUpdateEvent>
{
    ListenerMotion(FakeFly module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        if (event.getStage() != Stage.PRE || mc.player == null)
        {
            return;
        }

        if (module.requireElytra.getValue()
                && mc.player.getEquippedStack(EquipmentSlot.CHEST)
                            .getItem() != Items.ELYTRA)
        {
            return;
        }

        if (module.autoStart.getValue() && !mc.player.isGliding())
        {
            module.sendFallPacket();
            return;
        }

        if (!mc.player.isGliding())
        {
            return;
        }

        if (module.customPitch.getValue())
        {
            event.setPitch(module.pitch.getValue().floatValue());
        }

        if (module.rocketTimer.passed(module.fireworkDelay.getValue()))
        {
            int slot = InventoryUtil.findHotbarItem(Items.FIREWORK_ROCKET);
            if (slot != -1)
            {
                Locks.acquire(Locks.PLACE_SWITCH_LOCK, () ->
                {
                    int last = mc.player.getInventory().getSelectedSlot();
                    Hand hand = InventoryUtil.getHand(slot);
                    InventoryUtil.switchTo(slot);
                    mc.player.networkHandler.sendPacket(
                        new PlayerInteractItemC2SPacket(
                            hand, PacketUtil.nextSequence(),
                            mc.player.getYaw(), mc.player.getPitch()));
                    mc.player.swingHand(hand);
                    if (module.switchBack.getValue())
                    {
                        InventoryUtil.switchTo(last);
                    }
                });
            }
            module.rocketTimer.reset();
        }
    }
}
