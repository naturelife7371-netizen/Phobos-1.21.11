package me.earth.earthhack.pingbypass.proxy;

import me.earth.earthhack.pingbypass.protocol.PbCustomPayload;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityPosition;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.CommonPlayerSpawnInfo;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListHeaderS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.DimensionTypes;

import java.util.Collections;
import java.util.Optional;

public class PingBypassWorldSender {
    public static void sendWorld(ClientConnection manager) {
        MinecraftClient client = MinecraftClient.getInstance();
        Registry<DimensionType> dimensionTypes = client.getNetworkHandler()
            .getRegistryManager().getOrThrow(RegistryKeys.DIMENSION_TYPE);
        RegistryEntry<DimensionType> endType = dimensionTypes.getEntry(
            dimensionTypes.get(DimensionTypes.THE_END));

        CommonPlayerSpawnInfo spawnInfo = new CommonPlayerSpawnInfo(
            endType, World.END, 0L, GameMode.SPECTATOR, GameMode.SPECTATOR,
            false, false, Optional.empty(), 0, 0);
        manager.send(new GameJoinS2CPacket(
            1337, false, Collections.singleton(World.END), 1,
            client.options.getClampedViewDistance(),
            client.options.getSimulationDistance().getValue(),
            true, false, false, spawnInfo, false));

        manager.send(PbCustomPayload.createBrandPacket("PingBypass"));
        manager.send(new DifficultyS2CPacket(Difficulty.PEACEFUL, true));
        manager.send(new PlayerAbilitiesS2CPacket(new PlayerAbilities()));
        manager.send(new UpdateSelectedSlotS2CPacket(0));

        PlayerListHeaderS2CPacket headerFooter = new PlayerListHeaderS2CPacket(
            Text.literal(TextColor.RAINBOW + "Welcome to PingBypass!"),
            Text.literal(TextColor.LIGHT_PURPLE + "Use the proxy commands to send commands to the server!"));
        manager.send(headerFooter);

        manager.send(new GameMessageS2CPacket(Text.literal(
            "<" + TextColor.RAINBOW + "PingBypass" + TextColor.WHITE
                + "> Use the proxy command to send commands to the server."), false));

        manager.send(new PlayerPositionLookS2CPacket(
            0, new EntityPosition(new Vec3d(0.0, 240.0, 0.0), Vec3d.ZERO, 0.0F, 0.0F),
            Collections.<PositionFlag>emptySet()));
    }

}
