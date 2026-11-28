package me.earth.earthhack.impl.core.mixins.block;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.event.events.misc.CollisionEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.movement.jesus.Jesus;
import me.earth.earthhack.impl.modules.movement.phase.Phase;
import me.earth.earthhack.impl.modules.render.xray.XRay;
import me.earth.earthhack.impl.modules.render.xray.mode.XrayMode;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port of the legacy {@code Block} collision / XRay hooks.
 *
 * <p>In 1.21.11 the relevant methods are declared on {@link AbstractBlock}
 * with new names and descriptors, so the hooks are installed here instead of
 * on {@link Block}.</p>
 */
@Mixin(AbstractBlock.class)
public abstract class MixinAbstractBlockHooks
{
    private static final ModuleCache<XRay> XRAY = Caches.getModule(XRay.class);
    private static final ModuleCache<Jesus> JESUS = Caches.getModule(Jesus.class);
    private static final ModuleCache<Phase> PHASE = Caches.getModule(Phase.class);

    @Inject(
        method = "getCollisionShape(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/world/BlockView;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/block/ShapeContext;)" +
                 "Lnet/minecraft/util/shape/VoxelShape;",
        at = @At("RETURN"),
        cancellable = true)
    private void getCollisionShapeHook(BlockState state,
                                       BlockView world,
                                       BlockPos pos,
                                       ShapeContext context,
                                       CallbackInfoReturnable<VoxelShape> cir)
    {
        if (!JESUS.isEnabled() && !PHASE.isEnabled())
        {
            return;
        }

        VoxelShape shape = cir.getReturnValue();
        // Empty shapes (fluids) have no bounding box, but Jesus needs a Box
        // to replace in order to make them solid.
        Box bb = shape == null || shape.isEmpty()
                ? new Box(pos)
                : shape.getBoundingBox().offset(pos);

        Entity entity = context instanceof EntityShapeContext esc
                ? esc.getEntity()
                : null;
        Block block = (Object) this instanceof Block b ? b : null;

        CollisionEvent event = new CollisionEvent(pos, bb, entity, block);
        Jesus jesus = JESUS.get();
        if (jesus != null)
        {
            jesus.onCollision(event);
        }
        Phase phase = PHASE.get();
        if (phase != null)
        {
            phase.onCollision(event);
        }

        Box edited = event.getBB();
        if (edited != bb)
        {
            cir.setReturnValue(edited == null
                    ? VoxelShapes.empty()
                    : VoxelShapes.cuboid(edited.offset(-pos.getX(),
                                                       -pos.getY(),
                                                       -pos.getZ())));
        }
    }

    @Inject(
        method = "isShapeFullCube(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/world/BlockView;" +
                 "Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"),
        cancellable = true)
    private void isShapeFullCubeHook(BlockState state,
                                     BlockView world,
                                     BlockPos pos,
                                     CallbackInfoReturnable<Boolean> cir)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Simple)
        {
            if ((Object) this instanceof Block block)
            {
                cir.setReturnValue(XRAY.get().shouldRender(block));
            }
        }
    }

    @Inject(
        method = "getAmbientOcclusionLightLevel" +
                 "(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/world/BlockView;" +
                 "Lnet/minecraft/util/math/BlockPos;)F",
        at = @At("HEAD"),
        cancellable = true)
    private void ambientValueHook(BlockState state,
                                  BlockView world,
                                  BlockPos pos,
                                  CallbackInfoReturnable<Float> cir)
    {
        if (XRAY.isEnabled() && XRAY.get().getMode() == XrayMode.Opacity)
        {
            cir.setReturnValue(1.0F);
        }
    }

}
