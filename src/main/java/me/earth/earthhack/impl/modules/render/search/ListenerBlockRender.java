package me.earth.earthhack.impl.modules.render.search;

import me.earth.earthhack.impl.event.events.render.BlockRenderEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;

final class ListenerBlockRender extends ModuleListener<Search, BlockRenderEvent>
{
    public ListenerBlockRender(Search module)
    {
        super(module, BlockRenderEvent.class);
    }

    @Override
    public void invoke(BlockRenderEvent event)
    {
        if (module.toRender.size() >= 100000)
        {
            module.toRender.clear();
        }

        BlockPos mut = event.getPos();
        Block block = event.getState().getBlock();
        if (mc.player.getEntityPos().squaredDistanceTo(mut.getX(), mut.getY(), mut.getZ()) <= 65536
                && block != Blocks.AIR
                && module.isValid(block.getName().getString()))
        {
            BlockPos pos = mut.toImmutable();
            BlockState state = event.getState();

            Box bb = state.getCollisionShape(mc.world,pos).getBoundingBox().offset(pos)
                                    .offset(pos.getX(), pos.getY(), pos.getZ());

            int stateColor = module.getColor(state);
            float r = (float) (stateColor >> 24 & 255) / 255.0f;
            float g = (float) (stateColor >> 16 & 255) / 255.0f;
            float b = (float) (stateColor >> 8 & 255) / 255.0f;
            float a = (float) (stateColor & 255) / 255.0f;

            module.toRender.put(pos, new SearchResult(pos, bb, r, g, b, a));
        }
    }

}
