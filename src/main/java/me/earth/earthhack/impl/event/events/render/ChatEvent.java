package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Event;
import me.earth.earthhack.impl.core.ducks.gui.IGuiNewChat;
import net.minecraft.text.Text;

public abstract class ChatEvent extends Event
{
    protected final IGuiNewChat gui;

    public ChatEvent(IGuiNewChat gui)
    {
        this.gui = gui;
    }

    public abstract void invoke();

    public static class Clear extends ChatEvent
    {
        private boolean sent;

        public Clear(IGuiNewChat gui, boolean sent)
        {
            super(gui);
        }

        @Override
        public void invoke()
        {
            gui.invokeClearChat(sent);
        }

        public boolean clearsSent()
        {
            return sent;
        }

        public void setSent(boolean sent)
        {
            this.sent = sent;
        }
    }

    public static class Log extends ChatEvent
    {
        public Log(IGuiNewChat gui)
        {
            super(gui);
        }

        @Override
        public void invoke() { }
    }

    public static class Send extends ChatEvent
    {
        private Text chatComponent;
        private int chatLineId;
        private int updateCounter;
        private boolean displayOnly;

        public Send(IGuiNewChat gui,
                    Text chatComponent,
                    int chatLineId,
                    int updateCounter,
                    boolean displayOnly)
        {
            super(gui);
            this.chatComponent = chatComponent;
            this.chatLineId    = chatLineId;
            this.updateCounter = updateCounter;
            this.displayOnly   = displayOnly;
        }

        @Override
        public void invoke()
        {
            gui.invokeSetChatLine(chatComponent,
                    chatLineId,
                    updateCounter,
                    displayOnly);
        }

        public Text getChatComponent()
        {
            return chatComponent;
        }

        public void setChatComponent(Text chatComponent)
        {
            this.chatComponent = chatComponent;
        }

        public int getChatLineId()
        {
            return chatLineId;
        }

        public void setChatLineId(int chatLineId)
        {
            this.chatLineId = chatLineId;
        }

        public int getUpdateCounter()
        {
            return updateCounter;
        }

        public void setUpdateCounter(int updateCounter)
        {
            this.updateCounter = updateCounter;
        }

        public boolean isDisplayOnly()
        {
            return displayOnly;
        }

        public void setDisplayOnly(boolean displayOnly)
        {
            this.displayOnly = displayOnly;
        }
    }

}
