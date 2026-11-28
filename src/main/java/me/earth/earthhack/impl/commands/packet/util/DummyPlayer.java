package me.earth.earthhack.impl.commands.packet.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

import java.util.UUID;

public class DummyPlayer extends PlayerEntity implements Dummy
{
    public DummyPlayer(World worldIn)
    {
        super(worldIn, new GameProfile(UUID.randomUUID(), "Dummy-Player"));
    }

    @Override
    public boolean isSpectator()
    {
        return false;
    }

    @Override
    public boolean isCreative()
    {
        return false;
    }

    @Override
    public GameMode getGameMode()
    {
        return GameMode.SURVIVAL;
    }

}
