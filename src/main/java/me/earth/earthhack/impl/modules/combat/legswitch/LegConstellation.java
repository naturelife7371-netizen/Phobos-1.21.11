package me.earth.earthhack.impl.modules.combat.legswitch;

import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.minecraft.DamageUtil;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

import java.util.Map;

final class LegConstellation
{
    public final Map<BlockPos, BlockState> states;
    public final PlayerEntity player;
    public final BlockPos targetPos;
    public final BlockPos playerPos;
    public final BlockPos firstPos;
    public final BlockPos secondPos;
    public boolean firstNeedsObby;
    public boolean secondNeedsObby;
    public boolean invalid;

    public LegConstellation(PlayerEntity player,
                            BlockPos targetPos,
                            BlockPos playerPos,
                            BlockPos firstPos,
                            BlockPos secondPos,
                            Map<BlockPos, BlockState> states,
                            boolean firstNeedsObby,
                            boolean secondNeedsObby)
    {
        this.player          = player;
        this.targetPos       = targetPos;
        this.playerPos       = playerPos;
        this.firstPos        = firstPos;
        this.secondPos       = secondPos;
        this.states          = states;
        this.firstNeedsObby  = firstNeedsObby;
        this.secondNeedsObby = secondNeedsObby;
    }

    public boolean isValid(LegSwitch legSwitch,
                           PlayerEntity self,
                           BlockView access)
    {
        if (invalid || EntityUtil.isDead(player))
        {
            return false;
        }

        if (!PositionUtil.getPosition(player).equals(playerPos)
            || !access.getBlockState(playerPos).isReplaceable())
        {
            return false;
        }

        if (!legSwitch.checkPos(firstPos) || !legSwitch.checkPos(secondPos))
        {
            return false;
        }

        for (Map.Entry<BlockPos, BlockState> entry : states.entrySet())
        {
            if (!access.getBlockState(entry.getKey()).equals(entry.getValue()))
            {
                return false;
            }
        }

        float damage = DamageUtil.calculate(firstPos, self);
        if (damage > EntityUtil.getHealth(self) + 0.5
                || damage > legSwitch.maxSelfDamage.getValue())
        {
            return false;
        }

        damage = DamageUtil.calculate(secondPos, self);
        return !(damage > EntityUtil.getHealth(self) + 0.5)
                && !(damage > legSwitch.maxSelfDamage.getValue());
    }

    public void add(BlockPos pos, BlockState state)
    {
        states.put(pos, state);
    }

}