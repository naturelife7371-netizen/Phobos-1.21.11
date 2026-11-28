package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.movement.noslowdown.NoSlowDown;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoulSandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* Soul sand no longer overrides onEntityCollision; the slowdown hook now
 * lives in Block.onSteppedOn, guarded so only soul sand is affected. */
@Mixin(Block.class)
public abstract class MixinBlockSoulSand
{
    private static final ModuleCache<NoSlowDown>
        NO_SLOW_DOWN = Caches.getModule(NoSlowDown.class);
    private static final SettingCache<Boolean, BooleanSetting, NoSlowDown>
        SOUL_SAND = Caches.getSetting
            (NoSlowDown.class, BooleanSetting.class, "SoulSand", true);

    @Inject(
        method = "onSteppedOn",
        at = @At("HEAD"),
        cancellable = true)
    public void onEntityCollisionHook(World world,
                                      BlockPos pos,
                                      BlockState state,
                                      Entity entity,
                                      CallbackInfo info)
    {
        if ((Object) this instanceof SoulSandBlock
                && NO_SLOW_DOWN.isEnabled()
                && SOUL_SAND.getValue())
        {
            info.cancel();
        }
    }
}
