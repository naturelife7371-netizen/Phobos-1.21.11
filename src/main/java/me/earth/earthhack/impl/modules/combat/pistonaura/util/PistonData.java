package me.earth.earthhack.impl.modules.combat.pistonaura.util;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.math.position.PositionUtil;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;

public class PistonData implements Globals
{
    private final BlockPos crystalPos;
    private final PlayerEntity target;
    private final BlockPos startPos;
    private final Direction facing;
    private PistonStage[] order;
    private BlockPos redstonePos;
    private BlockPos pistonPos;
    private boolean valid;
    private boolean multi;

    public PistonData(PlayerEntity target,
                      BlockPos crystalPos,
                      Direction facing)
    {
        this.crystalPos = crystalPos;
        this.target     = target;
        this.startPos   = PositionUtil.getPosition(target);
        this.facing     = facing;
    }

    public boolean isValid()
    {
        return valid
                && order != null
                && EntityUtil.isValid(target, 9.0f)
                && startPos.equals(PositionUtil.getPosition(target));
    }

    public BlockPos getStartPos()
    {
        return startPos;
    }

    public BlockPos getCrystalPos()
    {
        return crystalPos;
    }

    public PlayerEntity getTarget()
    {
        return target;
    }

    public Direction getFacing()
    {
        return facing;
    }

    public BlockPos getRedstonePos()
    {
        return redstonePos;
    }

    public void setRedstonePos(BlockPos redstonePos)
    {
        this.redstonePos = redstonePos;
    }

    public BlockPos getPistonPos()
    {
        return pistonPos;
    }

    public void setPistonPos(BlockPos pistonPos)
    {
        this.pistonPos = pistonPos;
    }

    public void setValid(boolean valid)
    {
        this.valid = valid;
    }

    public PistonStage[] getOrder()
    {
        return order;
    }

    public void setOrder(PistonStage[] order)
    {
        this.order = order;
    }

    public boolean isMulti()
    {
        return multi;
    }

    public void setMulti(boolean multi)
    {
        this.multi = multi;
    }

}
