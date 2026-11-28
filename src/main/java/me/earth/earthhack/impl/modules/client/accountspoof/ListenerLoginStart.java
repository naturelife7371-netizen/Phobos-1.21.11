package me.earth.earthhack.impl.modules.client.accountspoof;

import me.earth.earthhack.impl.event.events.network.PacketEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;

import java.lang.reflect.Field;
import java.util.UUID;

final class ListenerLoginStart extends ModuleListener<AccountSpoof, PacketEvent.Send<LoginHelloC2SPacket>> {
    private static final Field NAME;
    private static final Field PROFILE_ID;

    static {
        try {
            NAME = LoginHelloC2SPacket.class.getDeclaredField("name");
            PROFILE_ID = LoginHelloC2SPacket.class.getDeclaredField("profileId");
            NAME.setAccessible(true);
            PROFILE_ID.setAccessible(true);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public ListenerLoginStart(AccountSpoof module) {
        super(module, PacketEvent.Send.class, LoginHelloC2SPacket.class);
    }

    @Override
    public void invoke(PacketEvent.Send<LoginHelloC2SPacket> event) {
        if (mc.isInSingleplayer() && !module.spoofSP.getValue()) {
            return;
        }

        UUID uuid;
        try {
            uuid = UUID.fromString(module.uuid.getValue());
        } catch (IllegalArgumentException e) {
            ChatUtil.sendMessageScheduled(TextColor.RED + "Bad UUID for AccountSpoof: " + e.getMessage());
            uuid = UUID.randomUUID();
        }

        LoginHelloC2SPacket packet = event.getPacket();
        try {
            NAME.set(packet, module.accountName.getValue());
            PROFILE_ID.set(packet, uuid);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

}
