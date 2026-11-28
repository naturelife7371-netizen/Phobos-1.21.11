package me.earth.earthhack.impl.commands.packet.util;

import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;

public class DummyScorePlayerTeam extends Team implements Dummy
{
    public DummyScorePlayerTeam()
    {
        super(new Scoreboard(), "Dummy-ScorePlayerTeam");
    }

}
