package me.earth.earthhack.impl.commands.packet.util;

import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.Text;

/**
 * ScoreboardEntry is a record in 1.21.11 and cannot be subclassed any more.
 * The factory keeps the original DummyScore entry point while producing an
 * equivalent modern immutable entry.
 */
public class DummyScore implements Dummy
{
    public static ScoreboardEntry create()
    {
        return new ScoreboardEntry("Dummy", 0, Text.literal("Dummy"),
                                   StyledNumberFormat.EMPTY);
    }
}
