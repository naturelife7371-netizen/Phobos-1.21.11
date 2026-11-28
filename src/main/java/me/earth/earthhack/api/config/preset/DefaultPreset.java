package me.earth.earthhack.api.config.preset;

import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.SettingContainer;
import me.earth.earthhack.api.util.PingBypassSupport;

public class DefaultPreset<M extends SettingContainer> extends ModulePreset<M>
{
    public DefaultPreset(M module)
    {
        super("reset", module, "Resets all settings to the default value.");
    }

    @Override
    public void apply()
    {
        for (Setting<?> setting : this.getModule().getSettings())
        {
            if (PingBypassSupport.isPingBypassModule(getModule())
                && ("Enabled".equalsIgnoreCase(setting.getName())
                     || "Protocol".equalsIgnoreCase(setting.getName()))) {
                continue;
            }

            setting.reset();
        }
    }

}
