package me.earth.earthhack.client.gui.legacy.visibility;

/** Port of impl/gui/visibility/VisibilitySupplier. */
@FunctionalInterface
public interface VisibilitySupplier {
    boolean isVisible();

    default VisibilitySupplier compose(VisibilitySupplier other) {
        return this;
    }
}
