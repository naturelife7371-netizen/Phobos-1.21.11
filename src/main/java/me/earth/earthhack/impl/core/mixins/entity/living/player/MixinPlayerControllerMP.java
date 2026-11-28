package me.earth.earthhack.impl.core.mixins.entity.living.player;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.event.bus.instance.Bus;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.core.ducks.network.ICPacketPlayerDigging;
import me.earth.earthhack.impl.core.ducks.network.IPlayerControllerMP;
import me.earth.earthhack.impl.event.events.misc.*;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.misc.tpssync.TpsSync;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class MixinPlayerControllerMP implements IPlayerControllerMP
{
    private static final ModuleCache<TpsSync> TPS_SYNC =
        Caches.getModule(TpsSync.class);
    private static final SettingCache<Boolean, BooleanSetting, TpsSync> MINE =
        Caches.getSetting(TpsSync.class, BooleanSetting.class, "Mine", false);

    @Invoker("syncSelectedSlot")
    @Override
    public abstract void syncItem();

    @Accessor("currentBreakingProgress")
    abstract float currentBreakingProgress();

    @Accessor("currentBreakingProgress")
    abstract void currentBreakingProgress(float progress);

    @Accessor("blockBreakingCooldown")
    abstract int blockBreakingCooldown();

    @Accessor("blockBreakingCooldown")
    abstract void blockBreakingCooldown(int delay);

    @Accessor("breakingBlock")
    @Override
    public abstract boolean isBreakingBlock();

    @Accessor("breakingBlock")
    @Override
    public abstract void setIsHittingBlock(boolean hitting);

    @Accessor("networkHandler")
    @Override
    public abstract ClientPlayNetworkHandler getConnection();

    @Override
    @Unique
    public int getItem()
    {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        return player == null ? 0 : player.getInventory().getSelectedSlot();
    }

    @Override
    @Unique
    public int getBlockHitDelay()
    {
        return blockBreakingCooldown();
    }

    @Override
    @Unique
    public void setBlockHitDelay(int delay)
    {
        blockBreakingCooldown(delay);
    }

    @Override
    @Unique
    public float getCurBlockDamageMP()
    {
        return currentBreakingProgress();
    }

    @Override
    @Unique
    public void setCurBlockDamageMP(float damage)
    {
        currentBreakingProgress(damage);
    }

    /** clickBlock -> attackBlock. */
    @Inject(
        method = "attackBlock(Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/util/math/Direction;)Z",
        at = @At("HEAD"),
        cancellable = true)
    public void clickBlockHook(BlockPos pos,
                               Direction facing,
                               CallbackInfoReturnable<Boolean> cir)
    {
        ClickBlockEvent event = new ClickBlockEvent(pos, facing);
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            cir.setReturnValue(true);
        }
    }

    /** resetBlockRemoving -> cancelBlockBreaking. */
    @Inject(
        method = "cancelBlockBreaking()V",
        at = @At("HEAD"),
        cancellable = true)
    public void resetBlockRemovingHook(CallbackInfo info)
    {
        ResetBlockEvent event = new ResetBlockEvent();
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            info.cancel();
        }
    }

    /** processRightClick(player, world, hand) -> interactItem(player, hand). */
    @Inject(
        method = "interactItem(Lnet/minecraft/entity/player/PlayerEntity;" +
                 "Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;",
        at = @At("HEAD"),
        cancellable = true)
    public void processClickHook(PlayerEntity player,
                                 Hand hand,
                                 CallbackInfoReturnable<ActionResult> cir)
    {
        RightClickItemEvent event =
                new RightClickItemEvent(player, player.getEntityWorld(), hand);

        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    /** processRightClickBlock -> interactBlock(player, hand, hitResult). */
    @Inject(
        method = "interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;" +
                 "Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)" +
                 "Lnet/minecraft/util/ActionResult;",
        at = @At("HEAD"),
        cancellable = true)
    public void clickBlockHook(ClientPlayerEntity player,
                               Hand hand,
                               BlockHitResult hitResult,
                               CallbackInfoReturnable<ActionResult> cir)
    {
        ClickBlockEvent.Right event = new ClickBlockEvent.Right(
                hitResult.getBlockPos(), hitResult.getSide(),
                hitResult.getPos(), hand);
        Bus.EVENT_BUS.post(event);

        if (event.isCancelled())
        {
            cir.setReturnValue(ActionResult.PASS);
        }
    }

    /** onPlayerDamageBlock -> updateBlockBreakingProgress. */
    @Inject(
        method = "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/util/math/Direction;)Z",
        at = @At("HEAD"),
        cancellable = true)
    public void onPlayerDamageBlock(BlockPos pos,
                                    Direction facing,
                                    CallbackInfoReturnable<Boolean> cir)
    {
        DamageBlockEvent event = new DamageBlockEvent(pos, facing,
                currentBreakingProgress(), blockBreakingCooldown());
        Bus.EVENT_BUS.post(event);

        currentBreakingProgress(event.getDamage());
        blockBreakingCooldown(event.getDelay());

        if (event.isCancelled())
        {
            cir.setReturnValue(true);
        }
    }

    @Redirect(
        method = "method_41930(Lnet/minecraft/block/BlockState;" +
                 "Lnet/minecraft/util/math/BlockPos;" +
                 "Lnet/minecraft/util/math/Direction;I)" +
                 "Lnet/minecraft/network/packet/Packet;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;" +
                     "calcBlockBreakingDelta(" +
                     "Lnet/minecraft/entity/player/PlayerEntity;" +
                     "Lnet/minecraft/world/BlockView;" +
                     "Lnet/minecraft/util/math/BlockPos;)F"))
    public float getPlayerRelativeBlockHardnessHook(BlockState state,
                                                    PlayerEntity player,
                                                    BlockView worldIn,
                                                    BlockPos pos)
    {
        return state.calcBlockBreakingDelta(player, worldIn, pos)
                * (TPS_SYNC.isEnabled() && MINE.getValue()
                        ? Managers.TPS.getFactor()
                        : 1);
    }

    /** updateController -> tick. */
    @Redirect(
        method = "tick()V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/" +
                     "ClientPlayerInteractionManager;syncSelectedSlot()V"))
    public void syncCurrentPlayItemHook(
            ClientPlayerInteractionManager playerControllerMP)
    {
        Locks.acquire(Locks.PLACE_SWITCH_LOCK, this::syncItem);
    }

    /** windowClick -> clickSlot (no ItemStack return in 1.21.11). */
    @Inject(
        method = "clickSlot(IIILnet/minecraft/screen/slot/SlotActionType;" +
                 "Lnet/minecraft/entity/player/PlayerEntity;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void windowClickHook(int windowId,
                                int slotId,
                                int mouseButton,
                                SlotActionType type,
                                PlayerEntity player,
                                CallbackInfo cir)
    {
        WindowClickEvent event = new WindowClickEvent(
                windowId, slotId, mouseButton, type, player);
        Bus.EVENT_BUS.post(event);
        if (event.isCancelled())
        {
            cir.cancel();
        }
    }

    @Inject(
        method = "clickSlot(IIILnet/minecraft/screen/slot/SlotActionType;" +
                 "Lnet/minecraft/entity/player/PlayerEntity;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/" +
                     "ClientPlayNetworkHandler;getComponentHasher()" +
                     "Lnet/minecraft/screen/sync/ComponentChangesHash$ComponentHasher;",
            shift = At.Shift.BEFORE),
        locals = LocalCapture.CAPTURE_FAILSOFT)
    private void postGetTransactionId(int windowId,
                                      int slotId,
                                      int mouseButton,
                                      SlotActionType type,
                                      PlayerEntity player,
                                      CallbackInfo cir,
                                      ScreenHandler handler)
    {
        Bus.EVENT_BUS.post(new PreSlotClickEvent(windowId, slotId, mouseButton,
                type, player, (short) handler.getRevision()));
    }

    // PingBypass PlayerActionC2SPacket redirects. 1.21.11 constructs dig
    // packets in sequenced lambdas with an extra sequence argument.
    @Redirect(
        method = "*",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/network/packet/c2s/play/" +
                     "PlayerActionC2SPacket$Action;Lnet/minecraft/util/math/" +
                     "BlockPos;Lnet/minecraft/util/math/Direction;)" +
                     "Lnet/minecraft/network/packet/c2s/play/PlayerActionC2SPacket;"))
    private PlayerActionC2SPacket initDigging3(
            PlayerActionC2SPacket.Action actionIn,
            BlockPos posIn,
            Direction facingIn)
    {
        return initDigging(new PlayerActionC2SPacket(
                actionIn, posIn, facingIn));
    }

    @Redirect(
        method = "*",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/network/packet/c2s/play/" +
                     "PlayerActionC2SPacket$Action;Lnet/minecraft/util/math/" +
                     "BlockPos;Lnet/minecraft/util/math/Direction;I)" +
                     "Lnet/minecraft/network/packet/c2s/play/PlayerActionC2SPacket;"))
    private PlayerActionC2SPacket initDigging4(
            PlayerActionC2SPacket.Action actionIn,
            BlockPos posIn,
            Direction facingIn,
            int sequence)
    {
        return initDigging(new PlayerActionC2SPacket(
                actionIn, posIn, facingIn, sequence));
    }

    private static PlayerActionC2SPacket initDigging(
            PlayerActionC2SPacket packet)
    {
        // The legacy packet-init redirects marked every digging packet from
        // these paths as normal, and the damage-block path also marked
        // STOP_DESTROY_BLOCK as client-side breaking.
        ((ICPacketPlayerDigging) packet).setNormalDigging(true);
        if (packet.getAction()
                == PlayerActionC2SPacket.Action.STOP_DESTROY_BLOCK)
        {
            ((ICPacketPlayerDigging) packet).setClientSideBreaking(true);
        }

        return packet;
    }
}
