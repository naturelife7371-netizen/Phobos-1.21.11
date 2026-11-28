package me.earth.earthhack.impl.modules.misc.chat;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.modules.misc.chat.util.LoggerMode;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.text.Text;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class ListenerPacket extends
        ModuleListener<Chat, PacketEvent.Receive<ChatMessageS2CPacket>>
{
    private static final Logger LOGGER = LogManager.getLogger();

    public ListenerPacket(Chat module)
    {
        super(module, PacketEvent.Receive.class, ChatMessageS2CPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Receive<ChatMessageS2CPacket> event)
    {
        if (module.log.getValue() == LoggerMode.Async)
        {
            Text content = event.getPacket().unsignedContent();
            LOGGER.info("[CHAT] {}", (content != null
                    ? content
                    : Text.literal(event.getPacket().body().content()))
                    .getString()
                    .replaceAll("\r", "\\\\r")
                    .replaceAll("\n", "\\\\n"));
        }
    }

}
