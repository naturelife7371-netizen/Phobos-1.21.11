package me.earth.earthhack.vanilla.mixins;

import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.misc.BlockDestroyEvent;
import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class MixinPlayerControllerMP
{
    /**
     * The redirected invocation is World.setBlockState(BlockPos, BlockState,
     * int), so the handler must accept the flags argument too. Forward to the
     * 4-arg overload with maxUpdateDepth = 512 to avoid re-entering this
     * redirect through the 3-arg method.
     */
    @SuppressWarnings("UnresolvedMixinReference")
    @Redirect(
        method = "breakBlock(Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"))
    private boolean setBlockStateHook(World world,
                                      BlockPos pos,
                                      BlockState newState,
                                      int flags)
    {
        BlockDestroyEvent event = new BlockDestroyEvent(Stage.PRE, pos);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            return false;
        }

        boolean result = world.setBlockState(pos, newState, flags, 512);
        if (result)
        {
            Bus.EVENT_BUS.post(new BlockDestroyEvent(Stage.POST, pos));
        }

        return result;
    }

}
