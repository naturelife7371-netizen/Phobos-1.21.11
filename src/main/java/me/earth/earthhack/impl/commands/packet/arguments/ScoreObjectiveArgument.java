package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.util.DummyScoreObjective;
import net.minecraft.scoreboard.ScoreboardObjective;

public class ScoreObjectiveArgument extends AbstractArgument<ScoreboardObjective>
{
    public ScoreObjectiveArgument()
    {
        super(ScoreboardObjective.class);
    }

    @Override
    public ScoreboardObjective fromString(String argument) throws ArgParseException
    {
        return new DummyScoreObjective();
    }

}
