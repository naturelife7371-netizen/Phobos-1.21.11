package me.earth.earthhack.pingbypass.proxy;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderInitializeS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.WorldProperties;
import net.minecraft.world.border.WorldBorder;

import java.lang.reflect.Field;

/**
 * {@link net.minecraft.server.management.PlayerList#updateTimeAndWeatherForPlayer(ServerPlayerEntity, ServerWorld)}
 */
public class TimeAndWeatherSender
{
    public static void updateTimeAndWeatherForPlayer(ClientConnection manager, World worldIn)
    {
        WorldBorder worldborder = worldIn.getWorldBorder();
        manager.send(new WorldBorderInitializeS2CPacket(worldborder));

        WorldProperties properties = worldIn.getLevelProperties();
        manager.send(new WorldTimeUpdateS2CPacket(
            properties.getTime(), properties.getTimeOfDay(),
            shouldTickTimeOfDay(worldIn)));
        manager.send(new PlayerSpawnPositionS2CPacket(properties.getSpawnPoint()));

        if (properties.isRaining())
        {
            manager.send(new GameStateChangeS2CPacket(
                GameStateChangeS2CPacket.RAIN_STARTED, 0.0F));
            manager.send(new GameStateChangeS2CPacket(
                GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED,
                worldIn.getRainGradient(1.0F)));
            manager.send(new GameStateChangeS2CPacket(
                GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED,
                worldIn.getThunderGradient(1.0F)));
        }
    }

    private static boolean shouldTickTimeOfDay(World world) {
        if (!(world instanceof ClientWorld clientWorld)) {
            return true;
        }

        try {
            Field field = ClientWorld.class.getDeclaredField("shouldTickTimeOfDay");
            field.setAccessible(true);
            return field.getBoolean(clientWorld);
        } catch (ReflectiveOperationException e) {
            return true;
        }
    }

}
