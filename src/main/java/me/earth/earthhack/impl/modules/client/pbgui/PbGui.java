package me.earth.earthhack.impl.modules.client.pbgui;

import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.client.gui.ClickGuiScreen;
import me.earth.earthhack.impl.modules.client.clickgui.ClickGui;
import me.earth.earthhack.impl.util.client.SimpleData;
import me.earth.earthhack.pingbypass.PingBypass;
import net.minecraft.client.gui.screen.Screen;

import java.awt.*;

public class PbGui extends ClickGui {
    private final Setting<Boolean> hint =
        register(new BooleanSetting("Hint", true));

    public PbGui() {
        super("PB-Gui");
        this.setData(new SimpleData(this, "Beautiful ClickGui by oHare for configuring the modules of the PingBypass"));
        this.color.setValue(new Color(255, 0, 0));
    }

    @Override
    protected Screen newClick() {
        // The archive used PingBypass.MODULES and the hint/Sync frames.
        return new ClickGuiScreen(screen, PingBypass.MODULES, hint.getValue(), true);
    }

    public boolean isHint() {
        return hint.getValue();
    }

}
