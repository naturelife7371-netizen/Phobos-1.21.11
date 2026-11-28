package me.earth.earthhack.impl.modules.client.pingbypass;

import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.impl.gui.module.impl.SimpleSubModule;
import me.earth.earthhack.impl.gui.visibility.VisibilitySupplier;

public class PingBypassSubmodule extends SimpleSubModule<PingBypassModule>
    implements VisibilitySupplier {
    public PingBypassSubmodule(PingBypassModule parent, String name, Category category) {
        super(parent, name, category);
    }

    @Override
    public boolean isVisible() {
        return getParent().isOld();
    }

    public boolean isModuleHidden() {
        return !isVisible();
    }

}
