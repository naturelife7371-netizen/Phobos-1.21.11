package me.earth.earthhack.impl.modules.render.norender;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.helpers.render.BlockESPBuilder;
import me.earth.earthhack.impl.util.helpers.render.IAxisESP;
import me.earth.earthhack.impl.util.render.Interpolation;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;

import java.awt.*;

final class ListenerPhaseBlocks extends ModuleListener<NoRender, Render3DEvent>
{
    private static final IAxisESP ESP = new BlockESPBuilder()
            .withColor(() -> new Color(255, 255, 255, 45))
            .withOutlineColor(() -> new Color(255, 255, 255, 120))
            .withLineWidth(() -> 1.0f)
            .build();

    public ListenerPhaseBlocks(NoRender module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (!module.renderPhaseBlocks())
        {
            return;
        }

        Box bb = mc.player.getBoundingBox();
        int minX = MathHelper.floor(bb.minX - 1.0);
        int maxX = MathHelper.floor(bb.maxX + 1.0);
        int minY = MathHelper.floor(bb.minY - 1.0);
        int maxY = MathHelper.floor(bb.maxY + 1.0);
        int minZ = MathHelper.floor(bb.minZ - 1.0);
        int maxZ = MathHelper.floor(bb.maxZ + 1.0);

        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int x = minX; x <= maxX; x++)
        {
            for (int y = minY; y <= maxY; y++)
            {
                for (int z = minZ; z <= maxZ; z++)
                {
                    pos.set(x, y, z);
                    BlockState state = mc.world.getBlockState(pos);
                    if (state.isAir() || !state.blocksMovement())
                    {
                        continue;
                    }

                    // Empty voxel shapes throw on getBoundingBox() in
                    // 1.21.11, so fall back to a full cube before reading it.
                    VoxelShape shape = state.getCollisionShape(mc.world, pos);
                    Box box = shape.isEmpty()
                            ? new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
                            : shape.getBoundingBox();
                    if (box.getLengthX() <= 0.0
                            || box.getLengthY() <= 0.0
                            || box.getLengthZ() <= 0.0)
                    {
                        box = new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                    }

                    box = box.offset(pos);
                    if (!bb.expand(0.01).intersects(box))
                    {
                        continue;
                    }

                    ESP.render(Interpolation.interpolateAxis(box));
                }
            }
        }
    }
}
