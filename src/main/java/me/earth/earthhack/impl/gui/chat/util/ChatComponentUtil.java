package me.earth.earthhack.impl.gui.chat.util;

import me.earth.earthhack.impl.core.ducks.util.IHoverEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.Text;

public class ChatComponentUtil
{
    /**
     * Convenience function calling
     * {@link IHoverEvent#setOffset(boolean)}.
     */
    public static HoverEvent setOffset(HoverEvent event)
    {
        if (event instanceof IHoverEvent)
        {
            return ((IHoverEvent) event).setOffset(false);
        }

        return new OffsetHoverEvent(event, false);
    }

    /**
     * 1.21.11 replacement for the duck patched HoverEvent: HoverEvent is an
     * immutable record-like interface, so the offset is carried by a small
     * delegating implementation instead.
     */
    private static final class OffsetHoverEvent implements HoverEvent, IHoverEvent
    {
        private final HoverEvent delegate;
        private final boolean offset;

        private OffsetHoverEvent(HoverEvent delegate, boolean offset)
        {
            this.delegate = delegate;
            this.offset = offset;
        }

        @Override
        public Action getAction()
        {
            return delegate.getAction();
        }

        public Text getValue()
        {
            if (delegate instanceof HoverEvent.ShowText)
            {
                return ((HoverEvent.ShowText) delegate).value();
            }

            return Text.empty();
        }

        @Override
        public HoverEvent setOffset(boolean offset)
        {
            if (this.offset == offset)
            {
                return this;
            }

            return new OffsetHoverEvent(delegate, offset);
        }

        @Override
        public boolean hasOffset()
        {
            return offset;
        }

        @Override
        public boolean equals(Object o)
        {
            if (o instanceof OffsetHoverEvent)
            {
                return delegate.equals(((OffsetHoverEvent) o).delegate);
            }

            return delegate.equals(o);
        }

        @Override
        public int hashCode()
        {
            return delegate.hashCode();
        }

        @Override
        public String toString()
        {
            return delegate.toString();
        }
    }

}
