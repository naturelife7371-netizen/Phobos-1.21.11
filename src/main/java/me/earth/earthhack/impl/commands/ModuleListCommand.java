package me.earth.earthhack.impl.commands;

import me.earth.earthhack.api.command.Command;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.util.interfaces.Displayable;
import me.earth.earthhack.impl.commands.util.CommandDescriptions;
import me.earth.earthhack.impl.gui.chat.AbstractTextComponent;
import me.earth.earthhack.impl.gui.chat.clickevents.SmartClickEvent;
import me.earth.earthhack.impl.gui.chat.components.SimpleComponent;
import me.earth.earthhack.impl.gui.chat.components.SuppliedComponent;
import me.earth.earthhack.impl.gui.chat.util.ChatComponentUtil;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import me.earth.earthhack.impl.util.text.ChatIDs;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleListCommand extends Command
{
    public ModuleListCommand()
    {
        super(new String[][]{{"modules"}});
        CommandDescriptions.register(this, "List all modules in the client." +
                " Leftclick a module to toggle it. Middleclick a module to" +
                " open the chatgui and get a list of its settings.");
    }

    @Override
    public void execute(String[] args)
    {
        Managers.CHAT.sendDeleteComponent(getComponent(),
                                          "moduleListCommand",
                                          ChatIDs.MODULE);
    }

    public static Text getComponent()
    {
        AbstractTextComponent component = new SimpleComponent("Modules: ");
        component.setWrap(true);

        List<Module> moduleList = Managers
                                    .MODULES
                                    .getRegistered()
                                    .stream()
                                    .sorted(Comparator
                                        .comparing(Displayable::getDisplayName))
                                    .collect(Collectors.toList());

        for (int i = 0; i < moduleList.size(); i++)
        {
            Module module = moduleList.get(i);
            if (module != null)
            {
                int finalI = i;
                AbstractTextComponent sibling =
                    new SuppliedComponent(() ->
                        (module.isEnabled()
                                ? TextColor.GREEN
                                : TextColor.RED) + module.getName()
                                + (finalI == moduleList.size() - 1 ? "" : ", "))
                    .setWrap(true);

                String toggleCommand = Commands.getPrefix()
                        + "toggle "
                        + module.getName();
                String insertionCommand = Commands.getPrefix()
                        + module.getName();
                Style style = Style.EMPTY
                        .withHoverEvent(
                            ChatComponentUtil.setOffset(
                                new HoverEvent.ShowText(Text.literal(module.getData()
                                                        .getDescription()))))
                        .withClickEvent(new SmartClickEvent(
                                ClickEvent.Action.RUN_COMMAND)
                        {
                            @Override
                            public String getValue()
                            {
                                return toggleCommand;
                            }
                        })
                        .withInsertion(insertionCommand);

                sibling.setStyle(style);
                component.append(sibling);
            }
        }

        return component;
    }

}
