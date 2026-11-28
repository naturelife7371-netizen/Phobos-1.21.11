package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.util.DummyScore;
import net.minecraft.scoreboard.ScoreboardEntry;

public class ScoreArgument extends AbstractArgument<ScoreboardEntry>
{
    public ScoreArgument()
    {
        super(ScoreboardEntry.class);
    }

    @Override
    public ScoreboardEntry fromString(String argument) throws ArgParseException
    {
        return DummyScore.create();
    }

}
