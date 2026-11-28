package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.impl.core.ducks.block.IBlock;
import net.minecraft.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Restores the legacy mutable {@code Block.slipperiness} behaviour.
 *
 * <p>In 1.21.11 the backing field lives on {@code AbstractBlock}, but the
 * accessor {@code getSlipperiness()} is declared on {@code Block}, so the
 * mixin targets the accessor's declaring class.</p>
 */
@Mixin(Block.class)
public abstract class MixinAbstractBlock implements IBlock
{
    @Unique private Float slipperinessOverride;

    @Unique
    @Override
    public void setSlipperiness(float slipperiness)
    {
        this.slipperinessOverride = slipperiness;
    }

    @Inject(method = "getSlipperiness",
            at = @At("RETURN"),
            cancellable = true)
    private void slipperinessHook(CallbackInfoReturnable<Float> info)
    {
        if (slipperinessOverride != null)
        {
            info.setReturnValue(slipperinessOverride);
        }
    }
}
