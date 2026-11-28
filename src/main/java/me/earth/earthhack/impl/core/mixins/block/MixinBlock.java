package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.impl.core.ducks.block.IBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashMap;
import java.util.Map;

/**
 * Kept on {@link Block} for the harvest-tool maps only.
 *
 * <p>The collision, full-cube and ambient-occlusion hooks that used to live
 * here targeted methods which no longer exist on {@code Block} in 1.21.11;
 * they now live on {@code AbstractBlock} in {@link MixinAbstractBlockHooks}.</p>
 */
@Mixin(Block.class)
public abstract class MixinBlock implements IBlock
{
    private final Map<BlockState, String> harvestToolNonForge = new HashMap<>();
    private final Map<BlockState, Integer> harvestLevelNonForge = new HashMap<>();

    @Shadow
    public abstract StateManager<Block, BlockState> getStateManager();

    @Unique
    @Override
    public void setHarvestLevelNonForge(String toolClass, int level)
    {
        for (BlockState state : this.getStateManager().getStates())
        {
            this.harvestToolNonForge.put(state, toolClass);
            this.harvestLevelNonForge.put(state, level);
        }
    }

    @Unique
    @Override
    public String getHarvestToolNonForge(BlockState state)
    {
        return harvestToolNonForge.get(state);
    }

    @Unique
    @Override
    public int getHarvestLevelNonForge(BlockState state)
    {
        Integer level = harvestLevelNonForge.get(state);
        return level == null ? -1 : level;
    }
}
