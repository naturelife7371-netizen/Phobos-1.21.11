package me.earth.earthhack.impl.modules.client.configs;

import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.client.gui.ClickGuiScreen;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.client.clickgui.ClickGui;
import me.earth.earthhack.impl.util.client.SimpleData;
import net.minecraft.client.gui.screen.Screen;

import java.awt.*;

public class ConfigModule extends ClickGui {
    public ConfigModule() {
        super("Config-Gui");
        this.setData(new SimpleData(this, "Gui for managing configs."));
        this.color.setValue(new Color(255, 0, 0));
    }

    @Override
    protected Screen newClick() {
        // The archive built a Click with a ConfigModuleManager and no
        // description frame. Keep both behaviours.
        ConfigModuleManager moduleManager = new ConfigModuleManager(Managers.CONFIG);
        return new ClickGuiScreen(screen, moduleManager,
                moduleManager.getCategories().toArray(new Category[0]),
                false, false);
    }

}
