package me.earth.earthhack.client.gui.legacy;

import me.earth.earthhack.api.setting.Setting;

/** Port of impl/gui/click/component/SettingComponent. */
public class LegacySettingComponent<V, S extends Setting<V>> extends LegacyComponent {
    protected final S setting;

    public LegacySettingComponent(String label, float posX, float posY,
                                  float offsetX, float offsetY, float width,
                                  float height, S setting) {
        super(label, posX, posY, offsetX, offsetY, width, height);
        this.setting = setting;
    }

    public S getSetting() {
        return setting;
    }
}
