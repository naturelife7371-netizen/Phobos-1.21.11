package me.earth.earthhack.impl.core.mixins.item;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.player.blocktweaks.BlockTweaks;
import me.earth.earthhack.impl.modules.player.freecam.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Mixin(EndCrystalItem.class)
public abstract class MixinItemEnderCrystal
{
    private static final ModuleCache<Freecam> FREECAM =
            Caches.getModule(Freecam.class);
    private static final ModuleCache<BlockTweaks> BLOCK_TWEAKS =
            Caches.getModule(BlockTweaks.class);

    @Redirect(
        method = "useOnBlock(Lnet/minecraft/item/ItemUsageContext;)Lnet/minecraft/util/ActionResult;",
        at = @At(
            value = "NEW",
            target = "net/minecraft/util/math/Box"))
    private Box newBBHook(double x1, double y1, double z1, double x2, double y2, double z2)
    {
        if (BLOCK_TWEAKS.returnIfPresent(BlockTweaks::areNewVerEntitiesActive, false))
        {
            return new Box(x1, y1, z1, x2, y2 - 1, z2);
        }

        return new Box(x1, y1, z1, x2, y2, z2);
    }

    @Redirect(
        method = "useOnBlock(Lnet/minecraft/item/ItemUsageContext;)Lnet/minecraft/util/ActionResult;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;" +
                            "getOtherEntities(" +
                            "Lnet/minecraft/entity/Entity;" +
                            "Lnet/minecraft/util/math/Box;" +
                            "Ljava/util/function/Predicate;)Ljava/util/List;"))
    private List<Entity> getEntitiesWithinAABBExcludingEntityHook(World world,
                                                                  Entity entityIn,
                                                                  Box bb,
                                                                  Predicate<? super Entity> predicate)
    {
        List<Entity> entities =
                world.getOtherEntities(entityIn, bb, predicate);

        if (FREECAM.isEnabled())
        {
            Entity player = MinecraftClient.getInstance().player;
            if (player == null)
            {
                return entities;
            }

            for (Entity entity : entities)
            {
                if (player.equals(entity))
                {
                    continue;
                }

                return entities;
            }

            return new ArrayList<>(0);
        }

        return entities;
    }

}
