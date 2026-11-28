package me.earth.earthhack.impl.core.mixins.item;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.freecam.Freecam;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockItem.class)
public abstract class MixinItemBlock
{
    private static final ModuleCache<Freecam> FREECAM =
            Caches.getModule(Freecam.class);

    /**
     * Legacy onItemUse/canPlaceBlockOnSide World.mayPlace redirects. 1.21.11
     * routes placement checks through ItemPlacementContext.canPlace(), called
     * from BlockItem.place.
     */
    @Redirect(
        method = "place(Lnet/minecraft/item/ItemPlacementContext;)Lnet/minecraft/util/ActionResult;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemPlacementContext;canPlace()Z"))
    public boolean canPlaceHook(ItemPlacementContext context)
    {
        if (FREECAM.isEnabled())
        {
            return mayPlace(context.getWorld(),
                            ((BlockItem) (Object) this).getBlock(),
                            context.getBlockPos(),
                            false,
                            null,
                            context.getPlayer());
        }

        return context.canPlace();
    }

    private boolean mayPlace(World world,
                             Block blockIn,
                             BlockPos pos,
                             boolean skip,
                             net.minecraft.util.math.Direction sidePlacedOn,
                             Entity placer)
    {
        BlockState state = world.getBlockState(pos);
        Box bb = skip
                ? null
                : blockIn.getDefaultState()
                    .getCollisionShape(world, pos, ShapeContext.absent())
                    .getBoundingBox();

        if (!isEmptyBox(bb)
                && !this.checkCollision(world, bb.offset(pos), placer))
        {
            return false;
        }
        else if (isCircuit(state) && blockIn == Blocks.ANVIL)
        {
            return true;
        }

        return state.isReplaceable();
    }

    private static boolean isEmptyBox(Box box)
    {
        return box == null
                || box.getLengthX() <= 0.0D
                || box.getLengthY() <= 0.0D
                || box.getLengthZ() <= 0.0D;
    }

    private static boolean isCircuit(BlockState state)
    {
        Block block = state.getBlock();
        return block instanceof AbstractRedstoneGateBlock
                || block == Blocks.REDSTONE_WIRE
                || block == Blocks.REDSTONE_BLOCK
                || block == Blocks.REDSTONE_TORCH
                || block == Blocks.REDSTONE_WALL_TORCH
                || block == Blocks.REPEATER
                || block == Blocks.COMPARATOR
                || block == Blocks.DAYLIGHT_DETECTOR
                || block == Blocks.PISTON
                || block == Blocks.STICKY_PISTON
                || block == Blocks.DISPENSER
                || block == Blocks.DROPPER
                || block == Blocks.OBSERVER
                || block == Blocks.HOPPER
                || block == Blocks.COMMAND_BLOCK
                || block == Blocks.REPEATING_COMMAND_BLOCK
                || block == Blocks.CHAIN_COMMAND_BLOCK;
    }

    private boolean checkCollision(World world, Box bb, Entity entityIn)
    {
        for (Entity entity : world.getOtherEntities(null, bb, e -> true))
        {
            if (entity != null
                    && entity.isAlive()
                    && entity.isCollidable(entityIn)
                    && !entity.equals(entityIn)
                    && !entity.equals(MinecraftClient.getInstance().player)
                    && (entityIn == null
                        || !entity.isConnectedThroughVehicle(entityIn)))
            {
                return false;
            }
        }

        return true;
    }
}
