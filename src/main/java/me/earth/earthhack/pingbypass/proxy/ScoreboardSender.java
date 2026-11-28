package me.earth.earthhack.pingbypass.proxy;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreUpdateS2CPacket;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ScoreboardSender {
    public static void sendScoreboard(Scoreboard scoreboardIn, ClientConnection manager)
    {
        if (scoreboardIn == null)
        {
            return;
        }

        Set<ScoreboardObjective> set = Sets.newHashSet();
        for (Team scoreplayerteam : scoreboardIn.getTeams())
        {
            manager.send(TeamS2CPacket.updateTeam(scoreplayerteam, true));
        }

        for (ScoreboardDisplaySlot slot : ScoreboardDisplaySlot.values())
        {
            ScoreboardObjective scoreobjective = scoreboardIn.getObjectiveForSlot(slot);
            if (scoreobjective != null && !set.contains(scoreobjective))
            {
                for (Packet<?> packet : getCreatePackets(scoreboardIn, scoreobjective))
                {
                    manager.send(packet);
                }

                set.add(scoreobjective);
            }
        }
    }

    private static List<Packet<?>> getCreatePackets(Scoreboard scoreBoard, ScoreboardObjective objective)
    {
        List <Packet<?>> list = Lists.newArrayList();
        list.add(new ScoreboardObjectiveUpdateS2CPacket(
            objective, ScoreboardObjectiveUpdateS2CPacket.ADD_MODE));

        for (ScoreboardDisplaySlot slot : ScoreboardDisplaySlot.values())
        {
            if (scoreBoard.getObjectiveForSlot(slot) == objective)
            {
                list.add(new ScoreboardDisplayS2CPacket(slot, objective));
            }
        }

        for (ScoreboardEntry score : scoreBoard.getScoreboardEntries(objective))
        {
            list.add(new ScoreboardScoreUpdateS2CPacket(
                score.owner(), objective.getName(), score.value(),
                Optional.ofNullable(score.display()),
                Optional.ofNullable(score.numberFormatOverride())));
        }

        return list;
    }

}
