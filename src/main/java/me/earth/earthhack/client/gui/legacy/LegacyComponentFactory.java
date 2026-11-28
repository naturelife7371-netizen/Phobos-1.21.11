package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BindSetting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.ColorSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.ListSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.api.setting.settings.StringSetting;

/** Creates the same component types the archived ModuleComponent created. */
public final class LegacyComponentFactory {
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static LegacyComponent create(Setting<?> setting, float posX,
                                         float posY, float offsetX,
                                         float offsetY, float width,
                                         float height) {
        if (setting instanceof BooleanSetting
                && !"enabled".equalsIgnoreCase(setting.name())) {
            return new LegacyBooleanComponent((BooleanSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        if (setting instanceof BindSetting) {
            return new LegacyKeybindComponent((BindSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        if (setting instanceof NumberSetting) {
            return new LegacyNumberComponent((NumberSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        if (setting instanceof EnumSetting) {
            return new LegacyEnumComponent((EnumSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        if (setting instanceof ColorSetting) {
            return new LegacyColorComponent((ColorSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        if (setting instanceof StringSetting) {
            return new LegacyStringComponent((StringSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        if (setting instanceof ListSetting) {
            return new LegacyListComponent((ListSetting) setting,
                    posX, posY, offsetX, offsetY, width, height);
        }
        return null;
    }

    private LegacyComponentFactory() { }
}
