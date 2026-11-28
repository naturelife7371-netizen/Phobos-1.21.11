package me.earth.earthhack.impl.modules.movement.step;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

final class ListenerRender extends ModuleListener<Step, Render3DEvent>
{
    public ListenerRender(Step module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        StepESP esp = module.esp.getValue();
        if (esp != StepESP.None)
        {
            BlockPos pos = PositionUtil.getPosition(mc.player, 1.0);
            BlockPos up2 = pos.up(2);
            if (mc.world.getBlockState(up2).blocksMovement())
            {
                if (esp == StepESP.Good)
                {
                    return;
                }

                module.renderPos(up2);
            }

            for (Direction facing : Direction.Type.HORIZONTAL)
            {
                BlockPos off = pos.offset(facing);
                if (!mc.world.getBlockState(off).blocksMovement())
                {
                    continue;
                }

                off = off.up();
                BlockState state = mc.world.getBlockState(off);
                if (state.blocksMovement()
                    && state.getCollisionShape(mc.world, off)
                        .equals(VoxelShapes.fullCube()))
                {
                    if (esp == StepESP.Bad)
                    {
                        module.renderPos(off);
                    }

                    continue;
                }

                BlockState up = mc.world.getBlockState(off.up());
                if (up.blocksMovement())
                {
                    if (esp == StepESP.Bad)
                    {
                        module.renderPos(off);
                    }

                    continue;
                }

                if (esp == StepESP.Good)
                {
                    module.renderPos(off);
                }
            }
        }
    }

}
