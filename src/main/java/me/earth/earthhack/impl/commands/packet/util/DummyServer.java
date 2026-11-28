package me.earth.earthhack.impl.commands.packet.util;

import com.mojang.datafixers.DataFixer;
import net.minecraft.command.permission.LeveledPermissionPredicate;
import net.minecraft.command.permission.PermissionPredicate;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.SaveLoader;
import net.minecraft.util.ApiServices;
import net.minecraft.util.SystemDetails;
import net.minecraft.util.profiler.log.DebugSampleLog;
import net.minecraft.world.GameMode;
import net.minecraft.world.chunk.ChunkLoadProgress;
import net.minecraft.world.level.storage.LevelStorage;

import java.io.IOException;
import java.net.Proxy;

@SuppressWarnings("NullableProblems")
public class DummyServer extends MinecraftServer
{
    public DummyServer(Thread thread,
                       LevelStorage.Session session,
                       ResourcePackManager dataPackManager,
                       SaveLoader saveLoader,
                       Proxy proxy,
                       DataFixer dataFixer,
                       ApiServices apiServices,
                       ChunkLoadProgress chunkLoadProgress)
    {
        super(thread, session, dataPackManager, saveLoader, proxy, dataFixer,
                apiServices, chunkLoadProgress);
    }

    @Override
    protected boolean setupServer() throws IOException
    {
        return false;
    }

    @Override
    public GameMode getDefaultGameMode()
    {
        return GameMode.SURVIVAL;
    }

    @Override
    public boolean isHardcore()
    {
        return false;
    }

    @Override
    public LeveledPermissionPredicate getOpPermissionLevel()
    {
        return LeveledPermissionPredicate.ALL;
    }

    @Override
    public PermissionPredicate getFunctionPermissions()
    {
        return PermissionPredicate.NONE;
    }

    @Override
    public boolean shouldBroadcastRconToOps()
    {
        return false;
    }

    @Override
    protected DebugSampleLog getDebugSampleLog()
    {
        return null;
    }

    @Override
    public boolean shouldPushTickTimeLog()
    {
        return false;
    }

    @Override
    public SystemDetails addExtraSystemDetails(SystemDetails details)
    {
        return details;
    }

    @Override
    public boolean isDedicated()
    {
        return false;
    }

    @Override
    public int getRateLimit()
    {
        return 0;
    }

    @Override
    public boolean isUsingNativeTransport()
    {
        return false;
    }

    @Override
    public boolean isRemote()
    {
        return false;
    }

    @Override
    public boolean shouldBroadcastConsoleToOps()
    {
        return false;
    }

    @Override
    public boolean isHost(net.minecraft.server.PlayerConfigEntry profile)
    {
        return false;
    }

    @Override
    public int getMaxPlayerCount()
    {
        return 0;
    }

    @Override
    public <T> T getOrThrow(
            net.fabricmc.fabric.api.resource.v1.DataResourceStore.Key<T> key)
    {
        return null;
    }

}
