package me.earth.earthhack.impl.commands.packet.util;

import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.Text;

public class DummyScoreObjective extends ScoreboardObjective implements Dummy
{
    public DummyScoreObjective()
    {
        super(new Scoreboard(), "Dummy-Objective", ScoreboardCriterion.DUMMY,
              Text.literal("Dummy-Objective"),
              ScoreboardCriterion.RenderType.INTEGER, false,
              StyledNumberFormat.EMPTY);
    }
}
