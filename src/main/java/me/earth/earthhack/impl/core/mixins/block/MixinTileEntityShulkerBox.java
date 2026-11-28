package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.core.ducks.entity.ITileEntityShulkerBox;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.movement.velocity.Velocity;
import net.minecraft.item.ItemStack;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShulkerBoxBlockEntity.class)
public abstract class MixinTileEntityShulkerBox implements ITileEntityShulkerBox
{
    private static final ModuleCache<Velocity>
        VELOCITY = Caches.getModule(Velocity.class);
    private static final SettingCache<Boolean, BooleanSetting, Velocity>
        SHULKERS = Caches.getSetting
            (Velocity.class, BooleanSetting.class, "Shulkers", false);

    @Override
    @Accessor(value = "inventory")
    public abstract DefaultedList<ItemStack> getItems();

    /** Legacy moveCollidedEntities -> pushEntities. */
    @Inject(
        method = "pushEntities(Lnet/minecraft/world/World;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/block/BlockState;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void moveCollidedEntitiesHook(World world,
                                         BlockPos pos,
                                         BlockState state,
                                         CallbackInfo info)
    {
        if (VELOCITY.isEnabled() && SHULKERS.getValue())
        {
            info.cancel();
        }
    }

}
