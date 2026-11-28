package me.earth.earthhack.impl.modules.misc.autoeat;

import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.client.ModuleUtil;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.item.consume.ConsumeEffect;

import static me.earth.earthhack.impl.util.minecraft.InventoryUtil.findInHotbar;

final class ListenerTick extends ModuleListener<AutoEat, TickEvent>
{
    public ListenerTick(AutoEat module)
    {
        super(module, TickEvent.class, 11);
    }

    @Override
    public void invoke(TickEvent event)
    {
        if (!event.isSafe())
        {
            module.lastSlot = -1;
            module.isEating = false;
            module.force    = false;
            module.server   = false;
            return;
        }

        module.force = module.always.getValue() || module.server;
        if (mc.player.getHungerManager().getFoodLevel() > module.hunger.getValue()
            && (!module.health.getValue()
                || !enemyCheck()
                || Managers.SAFETY.isSafe()
                    && EntityUtil.getHealth(mc.player,
                                    module.calcWithAbsorption.getValue())
                        > module.safeHealth.getValue()
                || !Managers.SAFETY.isSafe()
                    && EntityUtil.getHealth(mc.player,
                                    module.calcWithAbsorption.getValue())
                        > module.unsafeHealth.getValue())
            && (!module.absorption.getValue()
                || mc.player.getAbsorptionAmount()
                    > module.absorptionAmount.getValue())
            && !module.force)
        {
            if (module.isEating)
            {
                Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                              () -> InventoryUtil.switchTo(module.lastSlot));
                module.reset();
            }

            return;
        }

        // ItemFood/ItemFishFood became data components in 1.21. FOOD is the
        // direct replacement for the food check, bad effects live on CONSUMABLE.
        int slot = findInHotbar(s -> s.contains(DataComponentTypes.FOOD)
                && !hasBadEffect(s)
                && !s.isOf(Items.PUFFERFISH));
        if (slot == -1)
        {
            ModuleUtil.sendMessage(module, TextColor.RED
                                            + "No food found in your hotbar!");
            return;
        }

        if (module.lastSlot == -1)
        {
            module.lastSlot = mc.player.getInventory().getSelectedSlot();
        }

        Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                      () -> InventoryUtil.switchTo(slot));
        // EntityTrackerUpdateS2CPacket
        // TODO: mode packets???
        //  need to rebuild Minecraft eating behaviour for that
        //  start with PlayerInteractItemC2SPacket and send it again
        //  when server ends our eating With SPacketDataManagerThing?
        mc.options.useKey.setPressed(true);
        module.isEating  = true;
    }

    private boolean enemyCheck()
    {
        if (module.enemyRange.getValue() != 0.0f)
        {
            PlayerEntity entity = EntityUtil.getClosestEnemy();
            return entity != null
                    && entity.squaredDistanceTo(RotationUtil.getRotationPlayer())
                        < MathUtil.square(module.enemyRange.getValue());
        }

        return false;
    }

    private boolean hasBadEffect(ItemStack stack)
    {
        ConsumableComponent consumable =
                stack.get(DataComponentTypes.CONSUMABLE);
        if (consumable == null)
        {
            return false;
        }

        for (ConsumeEffect effect : consumable.onConsumeEffects())
        {
            if (effect instanceof ApplyEffectsConsumeEffect apply)
            {
                for (StatusEffectInstance instance : apply.effects())
                {
                    if (!instance.getEffectType().value().isBeneficial())
                    {
                        return true;
                    }
                }
            }
        }

        return false;
    }

}
