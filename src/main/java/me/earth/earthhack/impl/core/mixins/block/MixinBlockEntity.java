package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.impl.core.ducks.block.ITileEntity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(BlockEntity.class)
public abstract class MixinBlockEntity implements ITileEntity
{
    @Shadow public abstract void setCachedState(BlockState state);

    /** Legacy blockType field -> cachedState (1.21.11 stores a BlockState). */
    @Override
    public void setBlockType(Block block)
    {
        this.setCachedState(block.getDefaultState());
    }
}
