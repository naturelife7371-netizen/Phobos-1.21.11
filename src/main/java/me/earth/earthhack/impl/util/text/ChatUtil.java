package me.earth.earthhack.impl.util.text;

import me.earth.earthhack.api.util.PingBypassSupport;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.gui.IGuiNewChat;
import me.earth.earthhack.pingbypass.protocol.s2c.S2CChatPacket;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.message.MessageType;
import net.minecraft.text.Text;

import java.lang.reflect.Method;
import java.util.Random;
import java.util.function.Consumer;

public class ChatUtil implements Globals
{
    private static final Random RND = new Random();

    public static void sendMessage(String message)
    {
        sendMessage(message, 0);
    }

    public static void sendMessage(String message, int id)
    {
        sendComponent(Text.literal(message == null ? "null" : message), id);
    }

    public static void deleteMessage(int id)
    {
        applyIfPresent(chat -> deleteChatLine(chat, id));
    }

    public static void sendComponent(Text component)
    {
        sendComponent(component, 0);
    }

    public static void sendComponent(Text c, int id)
    {
        applyIfPresent(chat -> {
            if (PingBypassSupport.isServer())
            {
                Text string = Text.literal("<" + TextColor.DARK_RED
                        + "PingBypass" + TextColor.WHITE + "> ")
                        .append(c);
                sendPingBypassPacket(new S2CChatPacket(
                        string,
                        new MessageType(MessageType.CHAT_TEXT_DECORATION,
                                        MessageType.CHAT_TEXT_DECORATION),
                        id));
            }

            chat.addMessage(c);
        });
    }

    public static void applyIfPresent(Consumer<ChatHud> consumer)
    {
        ChatHud chat = getChatGui();
        if (chat != null)
        {
            consumer.accept(chat);
        }
    }

    public static ChatHud getChatGui()
    {
        // Really unnecessary tbh, but the original checked the InGameHud.
        if (mc.inGameHud != null)
        {
            return mc.inGameHud.getChatHud();
        }

        return null;
    }

    public static void sendMessageScheduled(String message)
    {
        mc.execute(() -> sendMessage(message));
    }

    public static String generateRandomHexSuffix(int places)
    {
        return "[" + Integer.toHexString((RND.nextInt() + 11)
                * RND.nextInt()).substring(0, places) + "]";
    }

    /**
     * The ping-bypass S2C hook lives outside the ported API. When that hook is
     * present it is invoked reflectively so this utility keeps the original
     * prefix-and-forward behaviour without a compile-time dependency on it.
     */
    private static void sendPingBypassPacket(S2CChatPacket packet)
    {
        try
        {
            Method method = PingBypassSupport.class.getMethod(
                    "sendPacket", S2CChatPacket.class);
            method.invoke(null, packet);
        }
        catch (ReflectiveOperationException ignored)
        {
            // No ping-bypass server hook on this side.
        }
    }

    /**
     * {@code deleteChatLine(int)} is added to ChatHud by the chat mixin. If the
     * mixin is unavailable, blank the line through the duck interface so the
     * message still disappears from the chat.
     */
    private static void deleteChatLine(ChatHud chat, int id)
    {
        try
        {
            Method method = ChatHud.class.getMethod("deleteChatLine", int.class);
            method.invoke(chat, id);
        }
        catch (ReflectiveOperationException ignored)
        {
            ((IGuiNewChat) chat).replace(Text.literal(""),
                                         id,
                                         false,
                                         false);
        }
    }

}
