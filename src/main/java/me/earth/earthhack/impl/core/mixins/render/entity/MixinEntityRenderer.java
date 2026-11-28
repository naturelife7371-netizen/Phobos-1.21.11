package me.earth.earthhack.impl.core.mixins.render.entity;

import com.mojang.blaze3d.systems.RenderSystem;
import me.earth.earthhack.impl.core.ducks.render.entity.IEntityRenderer;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.event.events.render.AspectRatioEvent;
import me.earth.earthhack.impl.event.events.render.BeginRenderHandEvent;
import me.earth.earthhack.impl.event.events.render.PreRenderHudEvent;
import me.earth.earthhack.impl.event.events.render.PreRenderHandEvent;
import me.earth.earthhack.impl.event.events.render.Render2DEvent;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.events.render.RenderEntitiesEvent;
import me.earth.earthhack.impl.event.events.render.RenderItemActivationEvent;
import me.earth.earthhack.impl.event.events.render.RenderSkyboxEvent;
import me.earth.earthhack.impl.event.events.render.WorldRenderEvent;
import me.earth.earthhack.impl.event.events.misc.ReachEvent;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import me.earth.earthhack.impl.modules.player.blocktweaks.BlockTweaks;
import me.earth.earthhack.impl.modules.player.raytrace.RayTrace;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.modules.render.blockhighlight.BlockHighlight;
import me.earth.earthhack.impl.modules.render.esp.ESP;
import me.earth.earthhack.impl.modules.render.norender.NoRender;
import me.earth.earthhack.impl.modules.render.weather.Weather;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.math.raytrace.RayTracer;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.misc.MutableWrapper;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.RaycastContext;
import com.mojang.blaze3d.systems.RenderSystem;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.Color;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 1.21.11 port of the old EntityRenderer/GameRenderer mixin.
 *
 * <p>The 1.12 render passes (renderWorldPass, renderHand with a pass index,
 * setupCameraTransform, renderRainSnow, setupFog/setFogColor, updateLightmap)
 * no longer exist. The event posts that used to hang from those passes are now
 * posted from the Fabric {@link WorldRenderEvents}/{@link HudRenderCallback}
 * hooks that occupy the same point in the 1.21.11 frame. No event listener was
 * removed; only the hook site changed.</p>
 */
@Mixin(GameRenderer.class)
public abstract class MixinEntityRenderer
    implements IEntityRenderer,
               me.earth.earthhack.impl.core.ducks.entity.IEntityRenderer
{
    private static final ModuleCache<NoRender> NO_RENDER =
        Caches.getModule(NoRender.class);
    private static final ModuleCache<BlockHighlight> BLOCK_HIGHLIGHT =
        Caches.getModule(BlockHighlight.class);
    private static final ModuleCache<BlockTweaks> BLOCK_TWEAKS =
        Caches.getModule(BlockTweaks.class);
    private static final ModuleCache<Weather> WEATHER =
        Caches.getModule(Weather.class);
    private static final ModuleCache<Management> MANAGEMENT =
        Caches.getModule(Management.class);
    private static final ModuleCache<RayTrace> RAYTRACE =
        Caches.getModule(RayTrace.class);
    private static final ModuleCache<Spectate> SPECTATE =
        Caches.getModule(Spectate.class);
    private static final AtomicBoolean REGISTERED = new AtomicBoolean();

    @Shadow @Final private MinecraftClient client;
    @Shadow @Final private Camera camera;
    @Shadow @Final private LightmapTextureManager lightmapTextureManager;
    @Shadow @Final private FogRenderer fogRenderer;
    @Shadow private float nauseaEffectTime;
    @Shadow private float fovMultiplier;
    @Shadow private float lastFovMultiplier;
    @Shadow private float skyDarkness;
    @Shadow private float lastSkyDarkness;
    @Shadow private boolean blockOutlineEnabled;

    @Shadow protected abstract void updateCameraState(float tickProgress);

    @Shadow protected abstract void renderHand(float tickDelta,
                                               boolean touchscreen,
                                               Matrix4f projectionMatrix);

    @Shadow public abstract Matrix4f getBasicProjectionMatrix(float tickDelta);

    // GameRenderer already exposes these names; shadow them instead of
    // generating a method with a colliding signature.
    @Override
    @Shadow
    public abstract MinecraftClient getClient();

    @Override
    @Shadow
    public abstract Camera getCamera();

    @Override
    @Shadow
    public abstract float getViewDistanceBlocks();

    @Override
    @Shadow
    public abstract float getFarPlaneDistance();

    @Override
    public float getFovMultiplier()
    {
        return this.fovMultiplier;
    }

    @Override
    public float getLastFovMultiplier()
    {
        return this.lastFovMultiplier;
    }

    @Override
    public float getSkyDarknessValue()
    {
        return this.skyDarkness;
    }

    @Override
    public float getLastSkyDarknessValue()
    {
        return this.lastSkyDarkness;
    }

    @Override
    public boolean isBlockOutlineEnabled()
    {
        return this.blockOutlineEnabled;
    }

    @Override
    public void invokeUpdateCameraState(float tickProgress)
    {
        this.updateCameraState(tickProgress);
    }

    @Override
    public void invokeRenderHand(float tickDelta,
                                 boolean touchscreen,
                                 Matrix4f projectionMatrix)
    {
        this.renderHand(tickDelta, touchscreen, projectionMatrix);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void registerFabricRenderEvents(CallbackInfo ci)
    {
        if (!REGISTERED.compareAndSet(false, true)) {
            return;
        }

        // A pass that failed to restore its off-screen target used to leave
        // RenderSystem's global output override pointing at a stale attachment.
        // Every world frame starts from the vanilla target so a module toggle
        // or an exception cannot colour the following frames.
        WorldRenderEvents.START_MAIN.register(context ->
        {
            clearOutputOverrides();
            Bus.EVENT_BUS.post(new RenderSkyboxEvent(
                    context,
                    context.gameRenderer().getCamera().getLastTickProgress()));
        });

        // Old renderWorldPass: after clear, and the renderEntities RETURN post.
        WorldRenderEvents.AFTER_ENTITIES.register(context ->
        {
            // Render3DEvent listeners are ordered by priority, and several
            // legacy modules (ESP, Tracers, FrameBufferManager) run at
            // Integer.MIN_VALUE. The render context must stay bound until the
            // last listener has returned; unbinding at a low bus priority
            // made those listeners dereference a null MatrixStack.
            try
            {
                Bus.EVENT_BUS.post(new Render3DEvent(context));
            }
            finally
            {
                RenderAdapter.unbindWorld();
            }
            Bus.EVENT_BUS.post(new RenderEntitiesEvent());
        });

        // Old renderRainSnow inject.
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(this::renderWeatherFabric);

        // Old drawSelectionBox redirect. Returning false suppresses the
        // 1.21.11 block outline, which is the closest hook to the old call.
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) ->
            BLOCK_HIGHLIGHT.isEnabled());

        // Old renderWorld RETURN post. guiScale was forced to 1 there.
        WorldRenderEvents.END_MAIN.register(context ->
        {
            clearOutputOverrides();
            // The old code forced GameOptions.guiScale to 1 here. In 1.21.11
            // that setter calls onResolutionChanged(), which deletes and
            // reinitialises the main framebuffer in the middle of world
            // rendering. Window.setScaleFactor only changes the coordinate
            // scale, so WorldRenderEvent still sees scale 1 without destroying
            // the active render target.
            int guiScale = client.getWindow().getScaleFactor();
            client.getWindow().setScaleFactor(1);
            try {
                Bus.EVENT_BUS.post(new WorldRenderEvent());
            } finally {
                client.getWindow().setScaleFactor(guiScale);
                clearOutputOverrides();
            }
        });

        // Old setupOverlayRendering inject + HUD render callback.
        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
        {
            Bus.EVENT_BUS.post(new PreRenderHudEvent());
            Bus.EVENT_BUS.post(new Render2DEvent(drawContext,
                                                 client.textRenderer,
                                                 client.getWindow(),
                                                 tickCounter.getTickProgress(true)));
        });
    }

    private static void clearOutputOverrides()
    {
        RenderSystem.outputColorTextureOverride = null;
        RenderSystem.outputDepthTextureOverride = null;
    }

    private void renderWeatherFabric(WorldRenderContext context)
    {
        if (WEATHER.isEnabled()) {
            WEATHER.get().render(context.gameRenderer()
                                        .getCamera()
                                        .getLastTickProgress());
        }
    }

    /**
     * The three old gluPerspective redirects (setupCameraTransform,
     * renderWorldPass, renderCloudsCheck) are one Matrix4f.perspective call in
     * 1.21.11, so they are intentionally merged here.
     */
    @Redirect(
        method = "getBasicProjectionMatrix",
        at = @At(
            value = "INVOKE",
            target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;",
            remap = false))
    private Matrix4f aspectRatioHook(Matrix4f matrix,
                                     float fovy,
                                     float aspect,
                                     float zNear,
                                     float zFar)
    {
        AspectRatioEvent event =
            new AspectRatioEvent(client.getWindow().getFramebufferWidth()
                                 / (float) client.getWindow()
                                                  .getFramebufferHeight());
        Bus.EVENT_BUS.post(event);
        return matrix.perspective(fovy, event.getAspectRatio(), zNear, zFar);
    }

    /**
     * Totem suppression moved from GameRenderer.showFloatingItem HEAD to the
     * InGameOverlayRenderer.setFloatingItem call it now delegates to. The
     * RenderItemActivationEvent is still posted with the current item renderer.
     */
    @Redirect(
        method = "showFloatingItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/hud/InGameOverlayRenderer;" +
                     "setFloatingItem(Lnet/minecraft/item/ItemStack;" +
                     "Lnet/minecraft/util/math/random/Random;)V"))
    private void renderItemActivationHook(InGameOverlayRenderer renderer,
                                          ItemStack stack,
                                          Random random)
    {
        RenderItemActivationEvent event =
            new RenderItemActivationEvent(client.getItemRenderer(),
                                          stack,
                                          ItemDisplayContext.GUI);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled()
            || NO_RENDER.returnIfPresent(NoRender::noTotems, false)
               && stack.getItem() == Items.TOTEM_OF_UNDYING) {
            return;
        }

        renderer.setFloatingItem(stack, random);
    }

    /**
     * 1.12 setupFog/setupFogColor are folded into FogRenderer.applyFog. The
     * returned Vector4f is the fog colour, and the NONE fog buffer is the
     * 1.21.11 equivalent of a zero fog density.
     */
    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/render/fog/FogRenderer;" +
                     "applyFog(Lnet/minecraft/client/render/Camera;" +
                     "ILnet/minecraft/client/render/RenderTickCounter;" +
                     "FLnet/minecraft/client/world/ClientWorld;)" +
                     "Lorg/joml/Vector4f;"))
    private Vector4f fogHook(FogRenderer renderer,
                             Camera camera,
                             int start,
                             RenderTickCounter tickCounter,
                             float tickProgress,
                             ClientWorld world)
    {
        Vector4f color =
            renderer.applyFog(camera, start, tickCounter, tickProgress, world);
        if (MANAGEMENT.isPresent()
            && MANAGEMENT.get().isUsingCustomFogColor())
        {
            Color custom = MANAGEMENT.get().getCustomFogColor();
            color.set(custom.getRed() / 255.0f,
                      custom.getGreen() / 255.0f,
                      custom.getBlue() / 255.0f,
                      custom.getAlpha() / 255.0f);
        }
        if (NO_RENDER.returnIfPresent(NoRender::noFog, false)) {
            RenderSystem.setShaderFog(
                fogRenderer.getFogBuffer(FogRenderer.FogType.NONE));
        }
        return color;
    }

    /**
     * getMouseOver no longer exists. The modern crosshair target call is
     * redirected so Reach, BlockTweaks.noMiningTrace and RayTrace can still
     * change the picked result before the client stores it.
     */
    @Redirect(
        method = "updateCrosshairTarget(F)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;" +
                     "getCrosshairTarget(FLnet/minecraft/entity/Entity;)" +
                     "Lnet/minecraft/util/hit/HitResult;"))
    private HitResult crosshairTargetHook(ClientPlayerEntity player,
                                          float tickDelta,
                                          Entity cameraEntity)
    {
        ReachEvent reachEvent = new ReachEvent(
            (float) player.getBlockInteractionRange(), 0.0f);
        Bus.EVENT_BUS.post(reachEvent);
        float extra = reachEvent.isCancelled() ? reachEvent.getReach() : 0.0f;

        double blockRange = player.getBlockInteractionRange() + extra;
        double entityRange = player.getEntityInteractionRange() + extra;
        HitResult result = extra == 0.0f
            ? player.getCrosshairTarget(tickDelta, cameraEntity)
            : computeCrosshair(player, cameraEntity, tickDelta,
                               blockRange, entityRange);

        if (BLOCK_TWEAKS.isEnabled()
            && BLOCK_TWEAKS.get().noMiningTrace()
            && result != null
            && result.getType() == HitResult.Type.ENTITY)
        {
            return cameraEntity.raycast(blockRange, tickDelta, false);
        }

        if (RAYTRACE.returnIfPresent(RayTrace::isActive, false)
            && client.world != null
            && cameraEntity != null)
        {
            Vec3d start = cameraEntity.getCameraPosVec(tickDelta);
            Vec3d look = cameraEntity.getRotationVec(tickDelta);
            double range = Math.max(blockRange, entityRange);
            Vec3d end = start.add(look.x * range,
                                  look.y * range,
                                  look.z * range);

            if (RAYTRACE.returnIfPresent(RayTrace::liquidCrystalPlace, false)
                && (player.isInFluid() || player.isSubmergedInWater()
                    || player.isInLava())
                && InventoryUtil.isHolding(Blocks.OBSIDIAN))
            {
                MutableWrapper<BlockPos> opposite = new MutableWrapper<>();
                BlockHitResult liquid = traceInLiquid(start, end,
                                                      opposite, true);
                if (liquid == null)
                {
                    liquid = traceInLiquid(start, end, opposite, false);
                }
                if (liquid != null
                    && liquid.getType() == HitResult.Type.BLOCK)
                {
                    if (liquid.getBlockPos().equals(opposite.get()))
                    {
                        return new BlockHitResult(liquid.getPos(),
                            liquid.getSide().getOpposite(),
                            liquid.getBlockPos(),
                            liquid.isInsideBlock());
                    }
                    return liquid;
                }
            }

            if (RAYTRACE.returnIfPresent(RayTrace::phaseCheck, false))
            {
                BlockHitResult phase = tracePhase(start, end);
                if (phase != null)
                {
                    return phase;
                }
            }
        }

        return result;
    }

    private HitResult computeCrosshair(ClientPlayerEntity player,
                                       Entity cameraEntity,
                                       float tickDelta,
                                       double blockRange,
                                       double entityRange)
    {
        Vec3d start = cameraEntity.getCameraPosVec(tickDelta);
        Vec3d look = cameraEntity.getRotationVec(tickDelta);
        double range = Math.max(blockRange, entityRange);
        Vec3d end = start.add(look.x * range,
                              look.y * range,
                              look.z * range);
        Box box = cameraEntity.getBoundingBox()
            .stretch(look.multiply(range))
            .expand(1.0, 1.0, 1.0);
        HitResult blockHit = cameraEntity.raycast(blockRange, tickDelta, false);
        EntityHitResult entityHit = ProjectileUtil.raycast(
            cameraEntity, start, end, box,
            EntityPredicates.CAN_HIT,
            MathHelper.square(entityRange));
        if (entityHit != null
            && entityHit.getPos().squaredDistanceTo(start)
               < blockHit.getPos().squaredDistanceTo(start))
        {
            return entityHit;
        }
        return blockHit;
    }

    private BlockHitResult traceInLiquid(Vec3d start,
                                         Vec3d end,
                                         MutableWrapper<BlockPos> opposite,
                                         boolean air)
    {
        Entity rotationPlayer = RotationUtil.getRotationPlayer();
        return RayTracer.traceTri(
            client.world, client.world, start, end, false, false, true,
            (block, pos, side) ->
            {
                if (side == null
                    || (rotationPlayer != null
                        && rotationPlayer.getBoundingBox()
                                         .intersects(new Box(pos))))
                {
                    return false;
                }

                BlockPos target = pos.offset(side);
                BlockPos up = target.up();
                if ((!air || (client.world.isAir(up)
                              && client.world.isAir(up.up())))
                    && client.world.getOtherEntities(
                        null,
                        new Box(up.getX(), up.getY(), up.getZ(),
                                up.getX() + 1.0, up.getY() + 2.0,
                                up.getZ() + 1.0),
                        entity -> true).isEmpty())
                {
                    return true;
                }

                target = pos.offset(side.getOpposite());
                up = target.up();
                if ((!air || (client.world.isAir(up)
                              && client.world.isAir(up.up())))
                    && client.world.getOtherEntities(
                        null,
                        new Box(up.getX(), up.getY(), up.getZ(),
                                up.getX() + 1.0, up.getY() + 2.0,
                                up.getZ() + 1.0),
                        entity -> true).isEmpty())
                {
                    opposite.set(pos);
                    return true;
                }

                return !(block instanceof FluidBlock)
                    && !(block instanceof AirBlock);
            },
            (block, pos, side) -> true);
    }

    private BlockHitResult tracePhase(Vec3d start, Vec3d end)
    {
        Entity rotationPlayer = RotationUtil.getRotationPlayer();
        return RayTracer.traceTri(
            client.world, client.world, start, end, false, false, true,
            (block, pos, side) ->
            {
                Box shape = client.world.getBlockState(pos)
                    .getCollisionShape(client.world, pos)
                    .getBoundingBox()
                    .offset(pos);
                if (rotationPlayer != null
                    && rotationPlayer.getBoundingBox().intersects(shape)
                    && pos.getY() > client.player.getY() + 0.25)
                {
                    return false;
                }
                if (side == null)
                {
                    return true;
                }
                for (Entity entity : client.world.getOtherEntities(
                    null, new Box(pos.offset(side))))
                {
                    if (entity == null
                        || entity.isRemoved()
                        || entity == client.player
                        || entity == rotationPlayer)
                    {
                        continue;
                    }
                    return false;
                }
                return true;
            },
            (block, pos, side) -> true);
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    public void hurtCameraEffectHook(MatrixStack matrices,
                                     float tickDelta,
                                     CallbackInfo ci)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noHurtCam, false)
            || ESP.isRendering) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("HEAD"))
    public void noNauseaHook(Camera camera,
                             float tickDelta,
                             boolean useFovSetting,
                             CallbackInfoReturnable<Float> cir)
    {
        if (NO_RENDER.returnIfPresent(NoRender::noNausea, false)) {
            this.nauseaEffectTime = -3.4028235E38f;
        }
        if (NO_RENDER.returnIfPresent(NoRender::dynamicFov, false)) {
            this.fovMultiplier = 1.0f;
            this.lastFovMultiplier = 1.0f;
        }
    }

    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
    public void preRenderHandHook(float tickDelta,
                                  boolean touchscreen,
                                  Matrix4f projectionMatrix,
                                  CallbackInfo ci)
    {
        BeginRenderHandEvent begin = new BeginRenderHandEvent();
        Bus.EVENT_BUS.post(begin);
        if (begin.isCancelled()) {
            ci.cancel();
            return;
        }

        Bus.EVENT_BUS.post(new PreRenderHandEvent());
    }

    @Override
    public void invokeOrientCamera(float partialTicks)
    {
        this.updateCameraState(partialTicks);
    }

    @Override
    public void invokeSetupCameraTransform(float partialTicks, int pass)
    {
        this.updateCameraState(partialTicks);
    }

    @Override
    public void invokeRenderHand(float partialTicks, int pass)
    {
        this.renderHand(partialTicks,
                        false,
                        getBasicProjectionMatrix(partialTicks));
    }

    @Override
    public void setLightmapUpdateNeeded(boolean needed)
    {
        if (needed) {
            lightmapTextureManager.update(0.0f);
        }
    }
}
