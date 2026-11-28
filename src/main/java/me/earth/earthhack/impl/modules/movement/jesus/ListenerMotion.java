package me.earth.earthhack.impl.modules.movement.jesus;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.impl.event.events.network.MotionUpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import net.minecraft.block.Block;
import net.minecraft.block.FluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

final class ListenerMotion extends ModuleListener<Jesus, MotionUpdateEvent>
{
    public ListenerMotion(Jesus module)
    {
        super(module, MotionUpdateEvent.class);
    }

    @Override
    public void invoke(MotionUpdateEvent event)
    {
        Entity entity = PositionUtil.getPositionEntity();
        if (entity == null
            || entity.isRemoved()
            || entity.isSneaking()
            || !module.timer.passed(800))
        {
            return;
        }

        switch (module.mode.getValue())
        {
            case Dolphin:
                if (PositionUtil.inLiquid()
                        && entity.fallDistance < 3.0f
                        && !entity.isSneaking())
                {
                    entity.setVelocity(entity.getVelocity().x, 0.1, entity.getVelocity().z);
                }

                return;
            case Trampoline:
                if (event.getStage() == Stage.PRE)
                {
                    if (PositionUtil.inLiquid(false) && !entity.isSneaking())
                    {
                        entity.setOnGround(false);
                    }

                    Block block =
                        mc.world.getBlockState(BlockPos.ofFloored(entity.getX(),
                                                            entity.getY(),
                                                            entity.getZ()))
                                                .getBlock();

                    if (module.jumped
                            && !mc.player.getAbilities().flying
                            && !entity.isTouchingWater())
                    {
                        if (entity.getVelocity().y < -0.3
                                || entity.isOnGround()
                                || mc.player.isHoldingOntoLadder())
                        {
                            module.jumped = false;
                            return;
                        }

                        entity.setVelocity(entity.getVelocity().x, entity.getVelocity().y / 0.9800000190734863 + 0.08, entity.getVelocity().z);
                        entity.setVelocity(entity.getVelocity().x, entity.getVelocity().y - 0.03120000000005, entity.getVelocity().z);
                    }

                    if (entity.isTouchingWater() || entity.isInLava())
                    {
                        entity.setVelocity(entity.getVelocity().x, 0.1, entity.getVelocity().z);
                        break;
                    }

                    if (!entity.isInLava()
                            && block instanceof FluidBlock
                            && entity.getVelocity().y < 0.2)
                    {
                        entity.setVelocity(entity.getVelocity().x, 0.5, entity.getVelocity().z);
                        module.jumped = true;
                    }
                }

                break;
            default:
        }

        if (event.getStage() == Stage.PRE
                && !PositionUtil.inLiquid()
                && PositionUtil.inLiquid(true)
                && !PositionUtil.isMovementBlocked()
                && entity.age % 2 == 0)
        {
            event.setY(event.getY() + 0.02);
        }
    }

}
