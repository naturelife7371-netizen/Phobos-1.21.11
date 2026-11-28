package me.earth.earthhack.impl.util.minecraft.blocks.states;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.SideShapeType;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * {@link BlockView} that delegates all its methods
 * to <tt>mc.world</tt> except
 * {@link IBlockStateHelper#getBlockState(BlockPos)}.
 * For the why read the documentation of of the
 * {@link IBlockStateHelper#addBlockState(BlockPos, BlockState)}
 * method.
 */
@SuppressWarnings({"NullableProblems", "unused"})
public class BlockStateHelper implements Globals, IBlockStateHelper
{
    private final Map<BlockPos, BlockState> states;
    private final Supplier<BlockView> world;

    public BlockStateHelper()
    {
        this(new HashMap<>());
    }

    public BlockStateHelper(Supplier<BlockView> world)
    {
        this(new HashMap<>(), world);
    }

    public BlockStateHelper(Map<BlockPos, BlockState> stateMap)
    {
        this(stateMap, () -> mc.world);
    }

    public BlockStateHelper(Map<BlockPos, BlockState> stateMap,
                            Supplier<BlockView> world)
    {
        this.states = stateMap;
        this.world = world;
    }

    /**
     * Returns an BlockState set by
     * {@link IBlockStateHelper#addBlockState(BlockPos, BlockState)},
     * or if none was found the BlockState from
     * {@link World#getBlockState(BlockPos)}.
     *
     * @param pos the position to get the BlockState for.
     * @return the BlockState at that Position.
     */
    @Override
    public BlockState getBlockState(BlockPos pos)
    {
        BlockState state = states.get(pos);
        if (state == null)
        {
            return world.get().getBlockState(pos);
        }

        return state;
    }

    @Override
    public FluidState getFluidState(BlockPos pos)
    {
        return world.get().getFluidState(pos);
    }

    @Override
    public int getHeight()
    {
        return world.get().getHeight();
    }

    @Override
    public int getBottomY()
    {
        return world.get().getBottomY();
    }

    /**
     * This Method is not ThreadSafe, unless you use the second
     * constructor with a Concurrent map. If you want to use
     * this method on another Thread you are better of
     * instantiating your own BlockStateManager.
     * <p></p>
     * Some modules used to set a BlockState in the world
     * to some other BlockState, do a calculation and then
     * set it back. That doesn't go well with Multithreading
     * and other stuff, so this Manager was created.
     * <p></p>
     * Use this Method to add the given BlockState.
     * The BlockState will not be added if a BlockState
     * is already added for that position.
     * You can then use {@link BlockUtil#getFacing(BlockPos, BlockView)}
     * for example.
     *
     * @param pos the position to change the BlockState at.
     * @param state the state that will be at that position.
     */
    @Override
    public void addBlockState(BlockPos pos, BlockState state)
    {
        states.putIfAbsent(pos.toImmutable(), state);
    }

    /**
     * Removes the custom BlockState at the given pos.
     *
     * @param pos the pos to remove.
     */
    @Override
    public void delete(BlockPos pos)
    {
        states.remove(pos);
    }

    /**
     *  Clears all BlockStates set by
     * {@link IBlockStateHelper#addBlockState(BlockPos, BlockState)}.
     */
    @Override
    public void clearAllStates()
    {
        states.clear();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos)
    {
        return world.get().getBlockEntity(pos);
    }

    public int getCombinedLight(BlockPos pos, int lightValue)
    {
        BlockView view = world.get();
        return view instanceof WorldView
                ? ((WorldView) view).getLightLevel(pos, lightValue)
                : view.getLuminance(pos);
    }

    public boolean isAirBlock(BlockPos pos)
    {
        return this.getBlockState(pos).isAir();
    }

    public Biome getBiome(BlockPos pos)
    {
        BlockView view = world.get();
        if (view instanceof WorldView)
        {
            return ((WorldView) view).getBiome(pos).value();
        }

        return mc.world.getBiome(pos).value();
    }

    public int getStrongPower(BlockPos pos, Direction direction)
    {
        return this.getBlockState(pos)
                   .getStrongRedstonePower(this, pos, direction);
    }

    public boolean isSideSolid(BlockPos pos, Direction side, boolean _default)
    {
        if (!mc.world.isValid(pos))
        {
            return _default;
        }

        Chunk chunk = mc.world.getChunk(pos);
        //noinspection ConstantConditions
        if (chunk == null
                || chunk.getHighestNonEmptySection() == Chunk.MISSING_SECTION)
        {
            return _default;
        }

        return this.getBlockState(pos)
                   .isSideSolid(this, pos, side, SideShapeType.FULL);
    }

}
