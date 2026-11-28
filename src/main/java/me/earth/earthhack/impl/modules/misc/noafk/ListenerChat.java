package me.earth.earthhack.impl.modules.misc.noafk;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.client.debug.ConsoleColors;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.text.Text;

final class ListenerChat extends
        ModuleListener<NoAFK, PacketEvent.Receive<ChatMessageS2CPacket>>
{
    public ListenerChat(NoAFK module)
    {
        super(module, PacketEvent.Receive.class, ChatMessageS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChatMessageS2CPacket> event)
    {
        if (module.autoReply.getValue())
        {
            Text content = event.getPacket().unsignedContent();
            String m = content != null
                    ? ConsoleColors.Formatted.apply(content)
                    : event.getPacket().body().content();
            if ((m.contains(module.color.getValue().getColor())
                    || module.color.getValue() == TextColor.Reset)
                        && m.contains(module.indicator.getValue()))
            {
                mc.getNetworkHandler().sendChatMessage(module.reply.getValue()
                        + module.message.getValue());
            }
        }
    }

}
