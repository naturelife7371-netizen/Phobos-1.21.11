package me.earth.earthhack.impl.modules.client.pingbypass.guis;

/** Legacy responder retained for {@link GuiPasswordField}. */
public final class GuiPageButtonList {
    private GuiPageButtonList() {
    }

    public interface GuiResponder {
        void setEntryValue(int id, String value);
    }
}
