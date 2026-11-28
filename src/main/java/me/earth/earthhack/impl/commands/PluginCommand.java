package me.earth.earthhack.impl.commands;

import me.earth.earthhack.api.command.Command;
import me.earth.earthhack.api.plugin.Plugin;
import me.earth.earthhack.api.plugin.PluginConfig;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.commands.util.CommandDescriptions;
import me.earth.earthhack.impl.gui.chat.util.ChatComponentUtil;
import me.earth.earthhack.impl.managers.client.PluginDescriptions;
import me.earth.earthhack.impl.managers.client.PluginManager;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.HoverEvent;

import java.util.Iterator;

public class PluginCommand extends Command
{
    public PluginCommand()
    {
        super(new String[][]{{"plugin"}});
        CommandDescriptions.register(this,
                "Get a list of the currently active plugins.");
    }

    @Override
    public boolean fits(String[] args)
    {
        return args[0].length() > 0
                && TextUtil.startsWith("plugins", args[0]);
    }

    @Override
    public void execute(String[] args)
    {
        MutableText component = Text.literal("Active Plugins: ");

        Iterator<PluginConfig> itr = PluginManager.getInstance()
                                                  .getPlugins()
                                                  .keySet()
                                                  .iterator();
        while (itr.hasNext())
        {
            PluginConfig config = itr.next();
            Plugin plugin = PluginManager.getInstance()
                                         .getPlugins()
                                         .get(config);
            if (plugin == null)
            {
                continue;
            }

            String description = PluginDescriptions.getDescription(plugin);
            if (description == null)
            {
                description = "A Plugin.";
            }

            component.append(
                Text.literal(TextColor.AQUA
                                        + config.getName()
                                        + (itr.hasNext()
                                            ? TextColor.WHITE + ", "
                                            : ""))
                    .setStyle(Style.EMPTY
                        .withHoverEvent(
                            ChatComponentUtil.setOffset(
                                new HoverEvent.ShowText(Text.literal(description))))));
        }

        ChatUtil.sendComponent(component);
    }

}
