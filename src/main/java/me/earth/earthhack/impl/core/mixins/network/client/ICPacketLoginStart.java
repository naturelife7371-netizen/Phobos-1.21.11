package me.earth.earthhack.impl.core.mixins.network.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.UUID;

/**
 * The old single {@code profile} field is now the record components
 * {@code name} and {@code profileId}. Keeping the duck setter means writing
 * both components; PingBypass already has a dedicated adapter for the same
 * conversion.
 */
@Mixin(LoginHelloC2SPacket.class)
public abstract class ICPacketLoginStart
{
    @Accessor("name")
    public abstract void setName(String name);

    @Accessor("profileId")
    public abstract void setProfileId(UUID profileId);

    public void setProfile(GameProfile profile)
    {
        setName(profile.name());
        setProfileId(profile.id());
    }
}
