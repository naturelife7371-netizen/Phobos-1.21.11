package me.earth.earthhack.impl.core.mixins.network;

import com.mojang.authlib.GameProfile;
import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.core.ducks.network.INetHandlerPlayClient;
import me.earth.earthhack.impl.core.ducks.network.server.ISPacketSetSlot;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.management.Management;
import me.earth.earthhack.impl.modules.misc.packets.Packets;
import me.earth.earthhack.impl.util.thread.Locks;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SetCursorItemS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class MixinNetHandlerPlayClient implements INetHandlerPlayClient
{
    private static final SettingCache
        <Boolean, BooleanSetting, Management> ACTIVE =
        Caches.getSetting(Management.class, BooleanSetting.class, "MotionService", true);
    private static final ModuleCache<Packets> PACKETS =
            Caches.getModule(Packets.class);

    @Shadow
    private GameProfile profile;

    @Shadow
    public abstract boolean isLoaded();

    @Shadow
    private void setPlayerLoaded() { }

    @Shadow
    private void setLoaded(boolean loaded) { }

    @Override
    public boolean isDoneLoadingTerrain()
    {
        return this.isLoaded();
    }

    @Override
    public void setDoneLoadingTerrain(boolean loaded)
    {
        if (loaded)
        {
            // Vanilla's path also sends PlayerLoadedC2SPacket, which the
            // server requires before processing gameplay packets.
            this.setPlayerLoaded();
        }
        else
        {
            // Allow the notification to be sent again after a world unload
            // or PingBypass rejoin.
            this.setLoaded(false);
        }
    }

    @Override
    public void setGameProfile(GameProfile gameProfile)
    {
        this.profile = gameProfile;
    }

    /**
     * 1.8's handleEntityTeleport -> 1.21.11's onEntityPositionSync. The old
     * "posRotationIncrements == 0" fast case is the interpolated
     * updateTrackedPositionAndAngles call; preserve it as an immediate
     * refreshPositionAndAngles when MiniTeleports is active.
     */
    @Redirect(
        method = "onEntityPositionSync(Lnet/minecraft/network/packet/s2c/play/EntityPositionSyncS2CPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;" +
                     "updateTrackedPositionAndAngles(Lnet/minecraft/util/math/Vec3d;FF)V"))
    public void updateTrackedPositionAndAnglesHook(Entity entity,
                                                   Vec3d position,
                                                   float yaw,
                                                   float pitch)
    {
        if (PACKETS.returnIfPresent(Packets::areMiniTeleportsActive, false))
        {
            entity.refreshPositionAndAngles(position, yaw, pitch);
        }
        else
        {
            entity.updateTrackedPositionAndAngles(position, yaw, pitch);
        }
    }

    @Redirect(
        method = "onTeam(Lnet/minecraft/network/packet/s2c/play/TeamS2CPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/scoreboard/Scoreboard;removeTeam(Lnet/minecraft/scoreboard/Team;)V"))
    public void getScoreboardHook(Scoreboard scoreboard, Team playerTeam)
    {
        if (scoreboard != null && playerTeam != null)
        {
            scoreboard.removeTeam(playerTeam);
        }
    }

    @Inject(
        method = "onPlayerPositionLook(Lnet/minecraft/network/packet/s2c/play/PlayerPositionLookS2CPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/ClientConnection;send(Lnet/minecraft/network/packet/Packet;)V",
            ordinal = 1,
            shift = At.Shift.BEFORE))
    public void handlePlayerPosLookHook(PlayerPositionLookS2CPacket packetIn, CallbackInfo ci)
    {
        Managers.ROTATION.setBlocking(true);
    }

    @Inject(
        method = "onPlayerPositionLook(Lnet/minecraft/network/packet/s2c/play/PlayerPositionLookS2CPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/ClientConnection;send(Lnet/minecraft/network/packet/Packet;)V",
            ordinal = 1,
            shift = At.Shift.AFTER))
    public void handlePlayerPosLookHookPost(PlayerPositionLookS2CPacket packetIn, CallbackInfo ci)
    {
        Managers.ROTATION.setBlocking(false);
    }

    @Redirect(
        method = "onUpdateSelectedSlot(Lnet/minecraft/network/packet/s2c/play/UpdateSelectedSlotS2CPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/player/PlayerInventory;setSelectedSlot(I)V"))
    public void handleHeldItemChangeHook(PlayerInventory inventoryPlayer, int value)
    {
        Locks.acquire(Locks.PLACE_SWITCH_LOCK,
                      () -> inventoryPlayer.setSelectedSlot(value));
    }

    @Inject(
        method = "onEntityVelocityUpdate(Lnet/minecraft/network/packet/s2c/play/EntityVelocityUpdateS2CPacket;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/Entity;setVelocityClient(Lnet/minecraft/util/math/Vec3d;)V",
            shift = At.Shift.BEFORE),
        locals = LocalCapture.CAPTURE_FAILHARD,
        cancellable = true)
    public void setVelocityHook(EntityVelocityUpdateS2CPacket packetIn,
                                 CallbackInfo ci,
                                 Entity entity0)
    {
        if (ACTIVE.getValue()
            && entity0 instanceof PlayerEntity
            && !(entity0 instanceof ClientPlayerEntity))
        {
            ci.cancel();
        }
    }

    @Shadow
    public abstract void onSetCursorItem(SetCursorItemS2CPacket packet);

    /**
     * A legacy {@code setWindowId(-1)} on SPacketSetSlot meant "set the cursor
     * stack"; 1.21.11 calls that path SetCursorItemS2CPacket instead.
     */
    @Inject(
        method = "onScreenHandlerSlotUpdate(Lnet/minecraft/network/packet/s2c/play/ScreenHandlerSlotUpdateS2CPacket;)V",
        at = @At("HEAD"),
        cancellable = true)
    public void setSlotCursorHook(ScreenHandlerSlotUpdateS2CPacket packet,
                                  CallbackInfo ci)
    {
        Integer windowId = ISPacketSetSlot.windowIdOverride(packet);
        if (windowId != null && windowId == -1)
        {
            ci.cancel();
            this.onSetCursorItem(new SetCursorItemS2CPacket(packet.getStack()));
        }
    }

}
