package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.util.DummyPlayer;
import net.minecraft.entity.player.PlayerEntity;

public class EntityPlayerArgument extends
        AbstractEntityPlayerArgument<PlayerEntity>
{
    public EntityPlayerArgument()
    {
        super(PlayerEntity.class);
    }

    @Override
    protected PlayerEntity create()
    {
        return new DummyPlayer(mc.world);
    }

}
