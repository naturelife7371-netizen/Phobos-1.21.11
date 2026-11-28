package me.earth.earthhack.impl.core.mixins;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.core.ducks.IMinecraft;
import me.earth.earthhack.impl.event.events.client.ShutDownEvent;
import me.earth.earthhack.impl.event.events.keyboard.ClickLeftEvent;
import me.earth.earthhack.impl.event.events.keyboard.ClickMiddleEvent;
import me.earth.earthhack.impl.event.events.keyboard.ClickRightEvent;
import me.earth.earthhack.impl.event.events.keyboard.KeyboardEvent;
import me.earth.earthhack.impl.event.events.misc.AbortEatingEvent;
import me.earth.earthhack.impl.event.events.misc.GameLoopEvent;
import me.earth.earthhack.impl.event.events.misc.TickEvent;
import me.earth.earthhack.impl.event.events.network.WorldClientEvent;
import me.earth.earthhack.impl.event.events.render.BeginRenderEvent;
import me.earth.earthhack.impl.event.events.render.GuiScreenEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.autoconfig.AutoConfig;
import me.earth.earthhack.impl.modules.player.multitask.MultiTask;
import me.earth.earthhack.impl.modules.player.sorter.Sorter;
import me.earth.earthhack.impl.modules.player.spectate.Spectate;
import me.earth.earthhack.impl.util.thread.Locks;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.server.SaveLoader;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.thread.ThreadExecutor;
import net.minecraft.world.level.storage.LevelStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;

@Mixin(MinecraftClient.class)
public abstract class MixinMinecraft implements IMinecraft
{
    private static final ModuleCache<Sorter> SORTER =
            Caches.getModule(Sorter.class);
    private static final ModuleCache<MultiTask> MULTI_TASK =
            Caches.getModule(MultiTask.class);
    private static final ModuleCache<Spectate> SPECTATE =
            Caches.getModule(Spectate.class);
    private static final ModuleCache<AutoConfig> CONFIG =
            Caches.getModule(AutoConfig.class);

    @Unique
    private static boolean isEarthhackRunning = true;

    @Unique
    private int gameLoop = 0;

    @Shadow
    private int itemUseCooldown;

    @Shadow
    private int attackCooldown;

    @Shadow
    @Final
    private RenderTickCounter.Dynamic renderTickCounter;

    @Shadow
    public ClientWorld world;

    @Shadow
    public ClientPlayerEntity player;

    @Shadow
    private void doItemUse() { }

    @Shadow
    private boolean doAttack() { return false; }

    @Shadow
    private void doItemPick() { }

    @Override
    public int getRightClickDelay()
    {
        return this.itemUseCooldown;
    }

    @Override
    public void setRightClickDelay(int delay)
    {
        this.itemUseCooldown = delay;
    }

    @Override
    public RenderTickCounter getTimer()
    {
        return this.renderTickCounter;
    }

    @Override
    public void click(Click type)
    {
        switch (type)
        {
            case RIGHT:
                this.doItemUse();
                break;
            case LEFT:
                this.doAttack();
                break;
            case MIDDLE:
                this.doItemPick();
                break;
            default:
        }
    }

    @Override
    public int getGameLoop()
    {
        return gameLoop;
    }

    @Override
    public boolean isEarthhackRunning()
    {
        return isEarthhackRunning;
    }

    /**
     * The legacy scheduledTasks queue is now the private {@code tasks} field of
     * {@link ThreadExecutor}. Mixin shadows only see members declared by the
     * target class, so this uses the inherited public {@code runTask()} pump to
     * drain that same queue on the client thread.
     */
    @Override
    @SuppressWarnings("unchecked")
    public void runScheduledTasks()
    {
        ThreadExecutor<Runnable> executor = (ThreadExecutor<Runnable>) (Object) this;
        while (executor.runTask())
        {
            // runTask() removes and executes one queued task; repeat until empty.
        }
    }

    @Inject(method = "run()V", at = @At("HEAD"))
    private void runGameLoopHead(CallbackInfo callbackInfo)
    {
        gameLoop++;
    }

    @Inject(method = "render(Z)V", at = @At("HEAD"))
    public void preRenderHook(CallbackInfo ci)
    {
        Bus.EVENT_BUS.post(new BeginRenderEvent());
    }

    @Inject(
            method = "render(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/profiler/Profiler;pop()V",
                    ordinal = 0,
                    shift = At.Shift.AFTER))
    private void post_ScheduledTasks(CallbackInfo callbackInfo)
    {
        Bus.EVENT_BUS.post(new GameLoopEvent());
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    public void runTickHook(CallbackInfo info)
    {
        Bus.EVENT_BUS.post(new TickEvent());
    }

    @Inject(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/world/ClientWorld;tick(Ljava/util/function/BooleanSupplier;)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER))
    private void postUpdateWorld(CallbackInfo info)
    {
        Bus.EVENT_BUS.post(new TickEvent.PostWorldTick());
    }

    @Inject(
            method = "tick()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Keyboard;pollDebugCrash()V",
                    ordinal = 0,
                    shift = At.Shift.AFTER))
    public void post_keyboardTickHook(CallbackInfo info)
    {
        if (!PingBypass.isServer())
        {
            Bus.EVENT_BUS.post(new KeyboardEvent.Post());
        }
    }

    @Inject(method = "tick()V", at = @At("RETURN"))
    public void runTickReturnHook(CallbackInfo info)
    {
        Bus.EVENT_BUS.post(new TickEvent.Post());
    }

    /*
     * KeyboardEvent key presses are restored in input.MixinKeyboardEvents via
     * Keyboard.onKey/onChar. KeyboardEvent.Post remains here at the late tick
     * point, guarded by !PingBypass.isServer().
     */

    @Inject(
            method = "doItemPick()V",
            at = @At("HEAD"),
            cancellable = true)
    public void middleClickMouseHook(CallbackInfo callbackInfo)
    {
        ClickMiddleEvent event = new ClickMiddleEvent();
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            callbackInfo.cancel();
        }
    }

    @Inject(
            method = "doItemUse()V",
            at = @At("HEAD"),
            cancellable = true)
    public void rightClickMouseHook(CallbackInfo callbackInfo)
    {
        ClickRightEvent event = new ClickRightEvent(this.itemUseCooldown);
        Bus.EVENT_BUS.post(event);

        this.itemUseCooldown = event.getDelay();
        if (event.isCancelled())
        {
            callbackInfo.cancel();
        }
    }

    @Redirect(
            method = "doItemUse()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"))
    private ActionResult processRightClickHook(ClientPlayerInteractionManager manager,
                                               PlayerEntity playerEntity,
                                               Hand hand)
    {
        try
        {
            Locks.PLACE_SWITCH_LOCK.lock();
            return manager.interactItem(playerEntity, hand);
        }
        finally
        {
            Locks.PLACE_SWITCH_LOCK.unlock();
        }
    }

    @Redirect(
            method = "doItemUse()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"))
    private ActionResult processRightClickBlockHook(ClientPlayerInteractionManager manager,
                                                    ClientPlayerEntity playerEntity,
                                                    Hand hand,
                                                    BlockHitResult hitResult)
    {
        try
        {
            Locks.PLACE_SWITCH_LOCK.lock();
            return manager.interactBlock(playerEntity, hand, hitResult);
        }
        finally
        {
            Locks.PLACE_SWITCH_LOCK.unlock();
        }
    }

    @Redirect(
            method = "doItemUse()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"))
    private ActionResult interactWithEntityHook(ClientPlayerInteractionManager manager,
                                                PlayerEntity playerEntity,
                                                Entity target,
                                                Hand hand)
    {
        try
        {
            Locks.PLACE_SWITCH_LOCK.lock();
            return manager.interactEntity(playerEntity, target, hand);
        }
        finally
        {
            Locks.PLACE_SWITCH_LOCK.unlock();
        }
    }

    @Redirect(
            method = "doItemUse()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactEntityAtLocation(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/hit/EntityHitResult;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"))
    private ActionResult interactWithEntity2Hook(ClientPlayerInteractionManager manager,
                                                 PlayerEntity playerEntity,
                                                 Entity target,
                                                 EntityHitResult hitResult,
                                                 Hand hand)
    {
        try
        {
            Locks.PLACE_SWITCH_LOCK.lock();
            return manager.interactEntityAtLocation(playerEntity, target, hitResult, hand);
        }
        finally
        {
            Locks.PLACE_SWITCH_LOCK.unlock();
        }
    }

    @Inject(
            method = "doAttack()Z",
            at = @At("HEAD"),
            cancellable = true)
    public void clickMouseHook(CallbackInfoReturnable<Boolean> cir)
    {
        ClickLeftEvent event = new ClickLeftEvent(this.attackCooldown);
        Bus.EVENT_BUS.post(event);

        this.attackCooldown = event.getLeftClickCounter();
        if (event.isCancelled())
        {
            cir.setReturnValue(false);
        }
    }

    @Redirect(
            method = "doAttack()Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"))
    public void attackEntityHook(ClientPlayerInteractionManager manager,
                                 PlayerEntity playerEntity,
                                 Entity targetEntity)
    {
        Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                () -> manager.attackEntity(playerEntity, targetEntity));
    }

    @Inject(
            method = "setScreen(Lnet/minecraft/client/gui/screen/Screen;)V",
            at = @At("HEAD"),
            cancellable = true)
    private <T extends Screen> void displayGuiScreenHook(T screen,
                                                          CallbackInfo info)
    {
        if (player == null && screen instanceof ChatScreen)
        {
            info.cancel();
            return;
        }

        GuiScreenEvent<T> event = new GuiScreenEvent<>(screen);
        Bus.EVENT_BUS.post(event, screen == null ? null : screen.getClass());

        if (event.isCancelled())
        {
            info.cancel();
        }
    }

    @Inject(method = "stop()V", at = @At("HEAD"))
    public void shutdownMinecraftAppletHook(CallbackInfo info)
    {
        Earthhack.getLogger().info("Shutting down 3arthh4ck.");

        // ShutDownEvent disables every DisablingModule through mc.execute(),
        // which runs immediately on 1.21.11's render thread. On 1.12.2 that
        // work was queued with addScheduledTask() and never ran during
        // shutdown, so configs captured the still-enabled modules. Save
        // before posting the event to keep that behaviour: enabled modules
        // must survive a client restart.
        try
        {
            Managers.CONFIG.saveAll();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }

        Bus.EVENT_BUS.post(new ShutDownEvent());
        Managers.THREAD.shutDown();
        isEarthhackRunning = false;
    }

    @Redirect(
            method = "handleBlockBreaking(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"))
    public boolean isHandActiveHook(ClientPlayerEntity playerSP)
    {
        return !MULTI_TASK.isEnabled() && playerSP.isUsingItem();
    }

    @Redirect(
            method = "doItemUse()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;isBreakingBlock()Z",
                    ordinal = 0),
            require = 1)
    public boolean isHittingBlockHook(ClientPlayerInteractionManager manager)
    {
        return !MULTI_TASK.isEnabled() && manager.isBreakingBlock();
    }

    @Inject(
            method = "joinWorld(Lnet/minecraft/client/world/ClientWorld;)V",
            at = @At("HEAD"))
    public void loadWorldHook(ClientWorld worldClient, CallbackInfo info)
    {
        if (world != null)
        {
            Bus.EVENT_BUS.post(new WorldClientEvent.Unload(world));
        }
    }

    @Inject(
            method = "disconnect(Lnet/minecraft/client/gui/screen/Screen;ZZ)V",
            at = @At("HEAD"))
    public void disconnectHook(Screen screen, boolean shouldDisconnectImmediately,
                               boolean isDisconnectingFromSingleplayer, CallbackInfo info)
    {
        if (world != null)
        {
            Bus.EVENT_BUS.post(new WorldClientEvent.Unload(world));
        }
    }

    @Inject(
            method = "getCameraEntity()Lnet/minecraft/entity/Entity;",
            at = @At("HEAD"),
            cancellable = true)
    public void getRenderViewEntityHook(CallbackInfoReturnable<Entity> cir)
    {
        if (SPECTATE.isEnabled())
        {
            cir.setReturnValue(SPECTATE.get().getRender());
        }
    }

    @Inject(
            method = "startIntegratedServer(Lnet/minecraft/world/level/storage/LevelStorage$Session;Lnet/minecraft/resource/ResourcePackManager;Lnet/minecraft/server/SaveLoader;Z)V",
            at = @At("HEAD"))
    public void launchIntegratedServerHook(LevelStorage.Session session,
                                           ResourcePackManager resourcePackManager,
                                           SaveLoader saveLoader,
                                           boolean usesFlatWorld,
                                           CallbackInfo ci)
    {
        if (CONFIG.isEnabled())
        {
            CONFIG.get().onConnect("singleplayer");
        }
    }

    @Redirect(
            method = "handleInputEvents()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"))
    public void processKeyBindsHook(PlayerInventory inventoryPlayer, int slot)
    {
        Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                () -> inventoryPlayer.setSelectedSlot(
                        SORTER.returnIfPresent(s -> s.getHotbarMapping(slot), slot)));
    }

    @Redirect(
            method = "handleInputEvents()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;stopUsingItem(Lnet/minecraft/entity/player/PlayerEntity;)V"))
    public void onStoppedUsingItemHook(ClientPlayerInteractionManager manager,
                                       PlayerEntity playerEntity)
    {
        Bus.EVENT_BUS.post(new AbortEatingEvent());
        Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                () -> manager.stopUsingItem(playerEntity));
    }

    @Redirect(
            method = "handleBlockBreaking(Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"))
    public boolean onPlayerDamageBlockHook(ClientPlayerInteractionManager manager,
                                           BlockPos posBlock,
                                           Direction directionFacing)
    {
        try
        {
            Locks.PLACE_SWITCH_LOCK.lock();
            return manager.updateBlockBreakingProgress(posBlock, directionFacing);
        }
        finally
        {
            Locks.PLACE_SWITCH_LOCK.unlock();
        }
    }

    /*
     * Mouse-wheel Sorter mapping is restored in input.MixinMouseScroll via
     * Mouse.onMouseScroll -> Scroller.scrollCycling. The number key selection
     * path above applies the same Sorter mapping.
     */

    /*
     * LEGACY: the old init() injection called Earthhack.preInit(). Fabric's
     * EarthHackClient.onInitializeClient now calls preInit(), and
     * vanilla.mixins.MixinMinecraft.onFinishedLoading calls init/postInit.
     * No preInit call is intentionally present here.
     */
}
