package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.impl.Earthhack;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndGatewayBlockEntity.class)
public abstract class MixinTileEntityEndGateway
{
    private static final MinecraftClient MC = MinecraftClient.getInstance();

    /**
     * Fixes a crash when entering the End on 2b2t.dev. 1.21.11 reads the
     * block-entity world directly from {@code shouldDrawSide}, so it must be
     * repaired before that method runs rather than replacing getBlockType().
     */
    @Inject(
        method = "shouldDrawSide",
        at = @At("HEAD"))
    public void shouldDrawSideHook(Direction direction,
                                   CallbackInfoReturnable<Boolean> info)
    {
        BlockEntity self = (BlockEntity) (Object) this;
        if (self.getWorld() == null)
        {
            if (MC.world != null)
            {
                self.setWorld(MC.world);
                if (MC.world.getBlockState(self.getPos()).getBlock() == null)
                {
                    Earthhack.getLogger().warn("EndGateway still null!");
                }
            }
            else
            {
                Earthhack.getLogger().warn("EndGateway still null!");
            }
        }
    }

}
