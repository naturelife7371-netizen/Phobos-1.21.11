package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.util.DummyBossInfo;
import net.minecraft.entity.boss.BossBar;

public class BossInfoArgument extends AbstractArgument<BossBar>
{
    public BossInfoArgument()
    {
        super(BossBar.class);
    }

    @Override
    public BossBar fromString(String argument) throws ArgParseException
    {
        return new DummyBossInfo();
    }

}
