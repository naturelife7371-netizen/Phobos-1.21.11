package me.earth.earthhack.impl.core.mixins.network.client;

import net.minecraft.network.message.ChatVisibility;
import net.minecraft.network.packet.c2s.common.ClientOptionsC2SPacket;
import net.minecraft.network.packet.c2s.common.SyncedClientOptions;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.21.11 folds every legacy client-settings field into one
 * {@link SyncedClientOptions} record. The old accessors are preserved by
 * rebuilding that record; the record component itself is final, so every
 * setter goes through the single {@code options} accessor.
 */
@Mixin(ClientOptionsC2SPacket.class)
public abstract class ICPacketClientSettings
{
    @Accessor("options")
    public abstract SyncedClientOptions accessOptions();

    @Accessor("options")
    public abstract void accessOptions(SyncedClientOptions options);

    public void setLang(String lang)
    {
        SyncedClientOptions options = accessOptions();
        accessOptions(new SyncedClientOptions(
            lang,
            options.viewDistance(),
            options.chatVisibility(),
            options.chatColorsEnabled(),
            options.playerModelParts(),
            options.mainArm(),
            options.filtersText(),
            options.allowsServerListing(),
            options.particleStatus()));
    }

    public void setView(int view)
    {
        SyncedClientOptions options = accessOptions();
        accessOptions(new SyncedClientOptions(
            options.language(),
            view,
            options.chatVisibility(),
            options.chatColorsEnabled(),
            options.playerModelParts(),
            options.mainArm(),
            options.filtersText(),
            options.allowsServerListing(),
            options.particleStatus()));
    }

    public void setChatVisibility(ChatVisibility chatVisibility)
    {
        SyncedClientOptions options = accessOptions();
        accessOptions(new SyncedClientOptions(
            options.language(),
            options.viewDistance(),
            chatVisibility,
            options.chatColorsEnabled(),
            options.playerModelParts(),
            options.mainArm(),
            options.filtersText(),
            options.allowsServerListing(),
            options.particleStatus()));
    }

    public void setEnableColors(boolean enableColors)
    {
        SyncedClientOptions options = accessOptions();
        accessOptions(new SyncedClientOptions(
            options.language(),
            options.viewDistance(),
            options.chatVisibility(),
            enableColors,
            options.playerModelParts(),
            options.mainArm(),
            options.filtersText(),
            options.allowsServerListing(),
            options.particleStatus()));
    }

    public void setModelPartFlags(int modelPartFlags)
    {
        SyncedClientOptions options = accessOptions();
        accessOptions(new SyncedClientOptions(
            options.language(),
            options.viewDistance(),
            options.chatVisibility(),
            options.chatColorsEnabled(),
            modelPartFlags,
            options.mainArm(),
            options.filtersText(),
            options.allowsServerListing(),
            options.particleStatus()));
    }

    public void setMainHand(Arm mainHand)
    {
        SyncedClientOptions options = accessOptions();
        accessOptions(new SyncedClientOptions(
            options.language(),
            options.viewDistance(),
            options.chatVisibility(),
            options.chatColorsEnabled(),
            options.playerModelParts(),
            mainHand,
            options.filtersText(),
            options.allowsServerListing(),
            options.particleStatus()));
    }

    public String getLang()
    {
        return accessOptions().language();
    }

    public int getView()
    {
        return accessOptions().viewDistance();
    }

    public ChatVisibility getChatVisibility()
    {
        return accessOptions().chatVisibility();
    }

    public boolean getEnableColors()
    {
        return accessOptions().chatColorsEnabled();
    }

    public int getModelPartFlags()
    {
        return accessOptions().playerModelParts();
    }

    public Arm getMainHand()
    {
        return accessOptions().mainArm();
    }
}
