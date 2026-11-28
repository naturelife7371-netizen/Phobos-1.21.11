package me.earth.earthhack.impl.commands.packet.util;

import net.minecraft.text.Text;
import net.minecraft.entity.boss.BossBar;

import java.util.UUID;

public class DummyBossInfo extends BossBar implements Dummy
{
    public DummyBossInfo()
    {
        super(UUID.randomUUID(),
                Text.literal("Dummy-Boss"),
                BossBar.Color.RED,
                BossBar.Style.NOTCHED_20);
    }

}
