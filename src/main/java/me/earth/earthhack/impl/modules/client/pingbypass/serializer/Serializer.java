package me.earth.earthhack.impl.modules.client.pingbypass.serializer;

/**
 * Turns an object into a ChatMessageC2SPacket
 * which then gets turned into a command by the
 * PingBypass.
 *
 * @param <T> type of object being serialized.
 */
public interface Serializer<T>
{
    /**
     * Creates a ChatMessageC2SPacket and
     * sends it to the PingBypass Proxy.
     *
     * @param object the object to send.
     */
    void serializeAndSend(T object);

}
