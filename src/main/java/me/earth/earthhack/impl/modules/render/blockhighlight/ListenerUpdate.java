package me.earth.earthhack.impl.modules.render.blockhighlight;

import me.earth.earthhack.impl.event.events.misc.UpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.entity.EntityNames;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

final class ListenerUpdate extends ModuleListener<BlockHighlight, UpdateEvent>
{
    public ListenerUpdate(BlockHighlight module)
    {
        super(module, UpdateEvent.class);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void invoke(UpdateEvent event)
    {
        if (mc.crosshairTarget != null)
        {
            switch (mc.crosshairTarget.getType())
            {
                case BLOCK:
                    BlockPos pos = ((net.minecraft.util.hit.BlockHitResult) mc.crosshairTarget).getBlockPos();
                    if (mc.world.getWorldBorder().contains(pos))
                    {
                        BlockState state = mc.world.getBlockState(pos);
                        if (!state.isAir())
                        {
                            /* Forge method, doesn't work in vanilla

                            ItemStack stack = state.getBlock().getPickBlock(
                                                            state,
                                                            mc.crosshairTarget,
                                                            mc.world,
                                                            pos,
                                                            mc.player);
                           */

                            ItemStack stack = new ItemStack(
                                    state.getBlock().asItem());

                            module.current = stack.getName().getString();
                            return;
                        }
                    }
                    break;
                case ENTITY:
                    Entity entity = ((net.minecraft.util.hit.EntityHitResult) mc.crosshairTarget).getEntity();
                    if (entity != null)
                    {
                        module.current = EntityNames.getName(entity);
                        return;
                    }
                    break;
                default:
            }
        }

        module.current = null;
    }

}
