package me.earth.earthhack.impl.core.ducks.gui;

import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;

/**
 * Duck interface for {@link net.minecraft.client.gui.hud.ChatHud}.
 */
public interface IGuiNewChat
{
    boolean replace(Text component,
                    int id,
                    boolean wrap,
                    boolean returnFirst);

    int getScrollPos();

    void setScrollPos(int pos);

    boolean getScrolled();

    void setScrolled(boolean scrolled);

    Text getChatComponent(int mouseX, int mouseY);

    void invokeSetChatLine(Text chatComponent,
                           int chatLineId,
                           int updateCounter,
                           boolean displayOnly);

    void invokeClearChat(boolean sent);

}
