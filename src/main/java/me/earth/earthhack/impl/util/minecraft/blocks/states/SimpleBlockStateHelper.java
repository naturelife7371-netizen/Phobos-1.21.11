package me.earth.earthhack.impl.util.minecraft.blocks.states;

import me.earth.earthhack.api.util.interfaces.Globals;
import net.minecraft.block.BlockState;
import net.minecraft.block.SideShapeType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

@SuppressWarnings("NullableProblems")
public enum SimpleBlockStateHelper implements Globals, IBlockStateHelper
{
    INSTANCE;

    @Override
    public void addBlockState(BlockPos pos, BlockState state) { }

    @Override
    public void delete(BlockPos pos) { }

    @Override
    public void clearAllStates() { }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos)
    {
        return mc.world.getBlockEntity(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos)
    {
        return mc.world.getFluidState(pos);
    }

    @Override
    public int getHeight()
    {
        return mc.world.getHeight();
    }

    @Override
    public int getBottomY()
    {
        return mc.world.getBottomY();
    }

    public int getCombinedLight(BlockPos pos, int lightValue)
    {
        return mc.world.getLightLevel(pos, lightValue);
    }

    @Override
    public BlockState getBlockState(BlockPos pos)
    {
        return mc.world.getBlockState(pos);
    }

    public boolean isAirBlock(BlockPos pos)
    {
        return mc.world.isAir(pos);
    }

    public Biome getBiome(BlockPos pos)
    {
        return mc.world.getBiome(pos).value();
    }

    public int getStrongPower(BlockPos pos, Direction direction)
    {
        return mc.world.getStrongRedstonePower(pos, direction);
    }

    public boolean isSideSolid(BlockPos pos, Direction side, boolean _default)
    {
        return this.getBlockState(pos)
                   .isSideSolid(mc.world, pos, side, SideShapeType.FULL);
    }
}
