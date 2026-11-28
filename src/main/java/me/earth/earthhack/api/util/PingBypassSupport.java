package me.earth.earthhack.api.util;

/**
 * Portability hook for the archived PingBypass checks in the core API.
 * The PingBypass server is a separate (unported) feature, so the client-side
 * behaviour is used until that feature is available on Fabric.
 */
public final class PingBypassSupport {
    private PingBypassSupport() {
        throw new AssertionError();
    }

    public static boolean isServer() {
        return false;
    }

    public static boolean isConnected() {
        return false;
    }

    public static boolean isPingBypassModule(Object module) {
        return module != null
                && "PingBypassModule".equals(module.getClass().getSimpleName());
    }
}
