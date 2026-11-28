package me.earth.earthhack.impl.core.mixins.item;

import me.earth.earthhack.impl.core.ducks.item.IITemFood;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.misc.EatEvent;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodComponent.class)
public abstract class MixinItemFood implements IITemFood
{
    /** Legacy ItemFood.potionId; 1.21.11 stores a list of effects instead. */
    @Override
    public StatusEffectInstance getPotionId()
    {
        return null;
    }

    /** Legacy ItemFood.onItemUseFinish -> FoodComponent.onConsume. */
    @Inject(
        method = "onConsume(Lnet/minecraft/world/World;" +
                 "Lnet/minecraft/entity/LivingEntity;" +
                 "Lnet/minecraft/item/ItemStack;" +
                 "Lnet/minecraft/component/type/ConsumableComponent;)V",
        at = @At("HEAD"))
    public void onItemUseFinishHook(World world,
                                    LivingEntity entity,
                                    ItemStack stack,
                                    ConsumableComponent consumable,
                                    CallbackInfo info)
    {
        if (entity instanceof PlayerEntity)
        {
            Bus.EVENT_BUS.post(new EatEvent(stack, entity));
        }
    }

}
