package me.earth.earthhack.client.gui.legacy.visibility;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.setting.Complexity;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.impl.managers.Managers;

import java.util.HashMap;
import java.util.Map;

/** Port of impl/gui/visibility/VisibilityManager used by the frame components. */
public class VisibilityManager {
    private static final VisibilitySupplier ALWAYS = () -> true;
    private final Map<Setting<?>, VisibilitySupplier> visibilities = new HashMap<>();

    public VisibilitySupplier getVisibility(Setting<?> setting) {
        return visibilities.getOrDefault(setting, ALWAYS);
    }

    public void registerVisibility(Setting<?> setting, VisibilitySupplier visibility) {
        if (visibility == null) {
            visibilities.remove(setting);
            return;
        }
        visibilities.compute(setting, (key, existing) ->
                existing == null ? visibility : visibility.compose(existing));
    }

    public boolean isVisible(Setting<?> setting) {
        // Mirrors SettingsModule.shouldDisplay(setting) without importing the
        // archived module: the Complexity setting is read by name from the
        // Settings module shell when present, otherwise Beginner is used.
        return complexity().shouldDisplay(setting)
                && getVisibility(setting).isVisible();
    }

    private Complexity complexity() {
        for (Module module : Managers.MODULES.getRegistered()) {
            if (!"Settings".equalsIgnoreCase(module.name())) {
                continue;
            }
            for (Setting<?> setting : module.settings()) {
                if ("Complexity".equalsIgnoreCase(setting.name())
                        && setting.value() instanceof Complexity) {
                    return (Complexity) setting.value();
                }
            }
        }
        return Complexity.Beginner;
    }
}
