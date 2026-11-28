package me.earth.earthhack.impl.modules.player.automine.util;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.modules.player.automine.AutoMine;
import me.earth.earthhack.impl.modules.player.speedmine.Speedmine;
import me.earth.earthhack.impl.modules.player.speedmine.mode.MineMode;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.minecraft.DamageUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.states.BlockStateHelper;
import me.earth.earthhack.impl.util.minecraft.blocks.states.IBlockStateHelper;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class CrystalConstellation extends Constellation implements Globals
{
    public CrystalConstellation(BlockView world, PlayerEntity player, BlockPos pos,
                                BlockPos playerPos, BlockState state, AutoMine autoMine)
    {
        super(world, player, pos, playerPos, state, autoMine);
    }

    @Override
    public boolean isValid(BlockView world, boolean checkPlayerState)
    {
        if (!autoMine.isValidCrystalPos(
            pos, autoMine.multiBreakCheck.getValue()
                && SPEEDMINE.returnIfPresent(Speedmine::getMode, MineMode.Smart)
                            .isMultiBreaking))
        {
            return false;
        }

        boolean result = superCheckNoPlayerPos(world, checkPlayerState);
        boolean correctPos = PositionUtil.getPosition(player).equals(playerPos);
        if (autoMine.damageCheck.getValue() && result && !correctPos)
        {
            IBlockStateHelper helper = new BlockStateHelper(() -> world);
            helper.addAir(pos);
            float damage = DamageUtil.calculate(pos, player, helper);
            if (damage > autoMine.minDmg.getValue())
            {
                if (autoMine.selfDmgCheck.getValue())
                {
                    float self = DamageUtil.calculate(pos, mc.player, helper);
                    return self <= autoMine.maxSelfDmg.getValue();
                }

                return true;
            }

            return false;
        }

        return result && correctPos;
    }

    protected boolean superCheckNoPlayerPos(BlockView world,
                                            boolean checkPlayerState)
    {
        BlockState s;
        return ((s = world.getBlockState(pos)).getBlock() == state.getBlock()
                || autoMine.multiBreakCheck.getValue()
                    && SPEEDMINE.returnIfPresent(Speedmine::getMode,
                                                 MineMode.Smart)
                                .isMultiBreaking
                    && s.getBlock() == Blocks.AIR)
            && (!checkPlayerState
                || world.getBlockState(playerPos).getBlock()
                    == playerState.getBlock());
    }

}
