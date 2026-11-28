package me.earth.earthhack.pingbypass.proxy;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;
import me.earth.earthhack.pingbypass.util.PbPacketUtil;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.pingbypass.PingBypass;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CGameProfile;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CPositionPacket;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.CommonPlayerSpawnInfo;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.StatisticsS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.world.WorldProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.Optional;

public class WorldSender implements Globals {
    private static final Logger LOGGER = LogManager.getLogger(WorldSender.class);

    public static void sendWorld(ClientWorld world, ClientPlayerEntity playerIn, ClientConnection manager) {
        @SuppressWarnings("ConstantConditions")
        String address = manager.getAddress() != null ? manager.getAddress().toString() : "local";
        LOGGER.info("{}[{}] logged in with entity id {} at ({}, {}, {})", playerIn.getName(), address, playerIn.getId(), playerIn.getX(), playerIn.getY(), playerIn.getZ());
        WorldProperties worldinfo = world.getLevelProperties();

        manager.send(new S2CGameProfile(playerIn));
        CommonPlayerSpawnInfo spawnInfo = new CommonPlayerSpawnInfo(
            world.getDimensionEntry(),
            world.getRegistryKey(),
            0L,
            mc.interactionManager.getCurrentGameMode(),
            mc.interactionManager.getPreviousGameMode(),
            world.isDebugWorld(),
            false,
            Optional.empty(),
            0,
            world.getSeaLevel());
        manager.send(new GameJoinS2CPacket(
            playerIn.getId(),
            worldinfo.isHardcore(),
            Collections.singleton(world.getRegistryKey()),
            1,
            mc.options.getClampedViewDistance(),
            mc.options.getSimulationDistance().getValue(),
            mc.options.getReducedDebugInfo().getValue(),
            true,
            false,
            spawnInfo,
            false));

        manager.send(new PlayerAbilitiesS2CPacket(playerIn.getAbilities()));
        manager.send(PbCustomPayload.createBrandPacket(ClientBrandRetriever.getClientModName()));
        manager.send(new DifficultyS2CPacket(worldinfo.getDifficulty(), worldinfo.isDifficultyLocked()));
        manager.send(new PlayerAbilitiesS2CPacket(playerIn.getAbilities()));
        manager.send(new UpdateSelectedSlotS2CPacket(playerIn.getInventory().getSelectedSlot()));

        manager.send(new EntityStatusS2CPacket(playerIn, getPermLevel(playerIn)));
        manager.send(new StatisticsS2CPacket(PingBypass.STATISTICS.getMap()));

        // TODO: send recipes

        ScoreboardSender.sendScoreboard(world.getScoreboard(), manager);
        // TODO: send players?  -> this.server.refreshStatusNextTick();

        manager.send(PbPacketUtil.chatPacket(
            Text.literal(TextColor.YELLOW + "You just joined the PingBypass!")));

        PlayerListSender.sendPlayerListData(manager, playerIn.networkHandler);
        TimeAndWeatherSender.updateTimeAndWeatherForPlayer(manager, world);

        /* TODO: ADD RESOURCE PACK!
        if (!this.server.getResourcePackUrl().isEmpty())
        {
            playerIn.loadResourcePack(this.server.getResourcePackUrl(), this.server.getResourcePackHash());
        } */

        for (StatusEffectInstance potioneffect : playerIn.getStatusEffects())
        {
            manager.send(new EntityStatusEffectS2CPacket(
                playerIn.getId(), potioneffect, false));
        }

        // TODO: send ridden entity?

        var handler = playerIn.currentScreenHandler;
        manager.send(new InventoryS2CPacket(
            handler.syncId, handler.getRevision(), handler.getStacks(), handler.getCursorStack()));
        manager.send(new ScreenHandlerSlotUpdateS2CPacket(
            -1, -1, -1, handler.getCursorStack()));

        ChunkSender.sendChunks(world, manager);
        EntitySender.sendEntities(world, manager);

        var changedEntries = playerIn.getDataTracker().getChangedEntries();
        if (changedEntries != null && !changedEntries.isEmpty())
        {
            manager.send(new EntityTrackerUpdateS2CPacket(playerIn.getId(), changedEntries));
        }

        manager.send(new S2CPositionPacket(
            Managers.POSITION.getX(), Managers.POSITION.getY(), Managers.POSITION.getZ(),
            Managers.ROTATION.getServerYaw(), Managers.ROTATION.getServerPitch(), Managers.POSITION.isOnGround()));
    }

    private static byte getPermLevel(ClientPlayerEntity player) {
        int level = player.isCreativeLevelTwoOp() ? 4 : 0;
        byte result;
        if (level <= 0)
        {
            result = 24;
        }
        else if (level >= 4)
        {
            result = 28;
        }
        else
        {
            result = (byte) (24 + level);
        }

        return result;
    }


}
