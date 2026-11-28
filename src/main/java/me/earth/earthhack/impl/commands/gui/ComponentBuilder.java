package me.earth.earthhack.impl.commands.gui;

import me.earth.earthhack.impl.gui.chat.clickevents.SmartClickEvent;
import me.earth.earthhack.impl.modules.client.commands.Commands;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;

public class ComponentBuilder
{
    private final MutableText base;
    private MutableText current;

    public ComponentBuilder(String start)
    {
        this(Text.literal(start));
    }

    public ComponentBuilder(MutableText base)
    {
        this.base = base;
        this.current = base;
    }

    public ComponentBuilder append()
    {
        base.append(current);
        return this;
    }

    public ComponentBuilder sibling(String siblingText)
    {
        return this.sibling(Text.literal(siblingText));
    }

    public ComponentBuilder sibling(MutableText sibling)
    {
        current = sibling;
        return this;
    }

    public ComponentBuilder addHover(String hoverText)
    {
        return this.addHover(HoverEvent.Action.SHOW_TEXT, Text.literal(hoverText));
    }

    public ComponentBuilder addHover(HoverEvent.Action actionIn, Text valueIn)
    {
        return this.addHover(new HoverEvent.ShowText(valueIn));
    }

    public ComponentBuilder addHover(HoverEvent event)
    {
        current.setStyle(current.getStyle().withHoverEvent(event));
        return this;
    }

    public ComponentBuilder addSmartClickEvent(String command)
    {
        return this.addClickEvent(
            new SmartClickEvent(ClickEvent.Action.RUN_COMMAND)
        {
            @Override
            public String getValue()
            {
                return Commands.getPrefix() + command;
            }
        });
    }

    public ComponentBuilder addClickEvent(ClickEvent event)
    {
        current.setStyle(current.getStyle().withClickEvent(event));
        return this;
    }

    public MutableText build()
    {
        return base;
    }

}
