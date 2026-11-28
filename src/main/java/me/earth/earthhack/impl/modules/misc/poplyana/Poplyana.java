package me.earth.earthhack.impl.modules.misc.poplyana;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.StringSetting;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.text.ChatIDs;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.entity.Entity;

/**
 * Totem pop counter. The client tag is always the first thing in the message,
 * followed by the player name and the number of totems they popped.
 */
public class Poplyana extends Module
{
    protected final Setting<String> tag =
        register(new StringSetting("Tag", "Poplyana"));
    protected final Setting<TextColor> tagColor =
        register(new EnumSetting<>("Tag-Color", TextColor.LightPurple));
    protected final Setting<TextColor> playerColor =
        register(new EnumSetting<>("Player-Color", TextColor.White));
    protected final Setting<TextColor> amountColor =
        register(new EnumSetting<>("Amount-Color", TextColor.Gold));
    protected final Setting<TextColor> textColor =
        register(new EnumSetting<>("Text-Color", TextColor.Gray));
    protected final Setting<Boolean> deaths =
        register(new BooleanSetting("Deaths", true));
    protected final Setting<Boolean> self =
        register(new BooleanSetting("Self", false));

    public Poplyana()
    {
        super("Poplyana", Category.Misc);
        this.listeners.add(new ListenerTotemPop(this));
        this.setData(new PoplyanaData(this));
    }

    protected void onPop(Entity player, int pops)
    {
        if (!isEnabled() || !shouldShow(player))
        {
            return;
        }

        String name = player.getName().getString();
        String message = tagColor.getValue().getColor()
                + tag.getValue()
                + textColor.getValue().getColor()
                + " \u00bb "
                + playerColor.getValue().getColor()
                + name
                + textColor.getValue().getColor()
                + " popped "
                + amountColor.getValue().getColor()
                + pops
                + textColor.getValue().getColor()
                + " totem"
                + (pops == 1 ? "." : "s.");

        Managers.CHAT.sendDeleteMessage(message, name, ChatIDs.POPLYANA);
    }

    protected void onDeath(Entity player, int pops)
    {
        if (!isEnabled() || !shouldShow(player) || !deaths.getValue())
        {
            return;
        }

        String name = player.getName().getString();
        String message = tagColor.getValue().getColor()
                + tag.getValue()
                + textColor.getValue().getColor()
                + " \u00bb "
                + playerColor.getValue().getColor()
                + name
                + textColor.getValue().getColor()
                + " died after popping "
                + amountColor.getValue().getColor()
                + pops
                + textColor.getValue().getColor()
                + " totem"
                + (pops == 1 ? "." : "s.");

        Managers.CHAT.sendDeleteMessage(message, name, ChatIDs.POPLYANA);
    }

    private boolean shouldShow(Entity player)
    {
        return self.getValue() || !player.equals(mc.player);
    }
}
