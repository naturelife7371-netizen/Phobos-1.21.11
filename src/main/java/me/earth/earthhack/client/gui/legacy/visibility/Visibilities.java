package me.earth.earthhack.client.gui.legacy.visibility;

import me.earth.earthhack.api.setting.Setting;

import java.util.Objects;
import java.util.function.Function;

/** Port of the utility used by the archived visibility managers. */
public final class Visibilities {
    public static final VisibilityManager VISIBILITY_MANAGER = new VisibilityManager();

    private Visibilities() { }

    public static <T, S extends Setting<T>> S requireNonNull(S setting) {
        return Objects.requireNonNull(setting);
    }

    public static void register(VisibilityManager manager,
                                VisibilitySupplier supplier,
                                Iterable<? extends Setting<?>> settings) {
        for (Setting<?> setting : settings) {
            manager.registerVisibility(setting, supplier);
        }
    }

    public static VisibilitySupplier andComposer(VisibilitySupplier supplier) {
        return withComposer(supplier, v -> v.isVisible() && supplier.isVisible());
    }

    public static VisibilitySupplier orComposer(VisibilitySupplier supplier) {
        return withComposer(supplier, v -> v.isVisible() || supplier.isVisible());
    }

    public static VisibilitySupplier withComposer(
            VisibilitySupplier supplier,
            Function<VisibilitySupplier, Boolean> composer) {
        return new VisibilitySupplier() {
            @Override
            public boolean isVisible() {
                return supplier.isVisible();
            }

            @Override
            public VisibilitySupplier compose(VisibilitySupplier other) {
                return () -> composer.apply(other);
            }
        };
    }
}
