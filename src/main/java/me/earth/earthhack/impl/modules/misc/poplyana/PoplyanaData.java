package me.earth.earthhack.impl.modules.misc.poplyana;

import me.earth.earthhack.api.module.data.DefaultData;

final class PoplyanaData extends DefaultData<Poplyana>
{
    PoplyanaData(Poplyana module)
    {
        super(module);
        register("Tag", "The client name shown first in every message.");
        register("Tag-Color", "Color of the client tag.");
        register("Player-Color", "Color of the player name.");
        register("Amount-Color", "Color of the totem amount.");
        register("Text-Color", "Color of the rest of the message.");
        register(module.deaths, "Shows a message when a player dies after popping totems.");
        register(module.self, "Also shows your own totem pops.");
    }

    @Override
    public int getColor()
    {
        return 0xffb050d0;
    }

    @Override
    public String getDescription()
    {
        return "Shows totem pops with the client tag first: Tag \u00bb Player popped X totems.";
    }
}
