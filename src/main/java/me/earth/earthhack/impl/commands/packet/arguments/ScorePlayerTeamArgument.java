package me.earth.earthhack.impl.commands.packet.arguments;

import me.earth.earthhack.impl.commands.packet.AbstractArgument;
import me.earth.earthhack.impl.commands.packet.exception.ArgParseException;
import me.earth.earthhack.impl.commands.packet.util.DummyScorePlayerTeam;
import net.minecraft.scoreboard.Team;

public class ScorePlayerTeamArgument extends AbstractArgument<Team>
{
    public ScorePlayerTeamArgument()
    {
        super(Team.class);
    }

    @Override
    public Team fromString(String argument) throws ArgParseException
    {
        return new DummyScorePlayerTeam();
    }

}
