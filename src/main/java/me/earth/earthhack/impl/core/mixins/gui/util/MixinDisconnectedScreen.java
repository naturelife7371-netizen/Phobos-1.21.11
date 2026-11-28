package me.earth.earthhack.impl.core.mixins.gui.util;

import me.earth.earthhack.impl.core.ducks.gui.util.IGuiDisconnected;

import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.DisconnectionInfo;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Arrays;
import java.util.List;

/**
 * 1.21.11 stores the legacy reason/message pair in the screen title and in a
 * {@link DisconnectionInfo}; the multiline list is derived from that message.
 */
@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen implements IGuiDisconnected
{
    @Shadow private Screen parent;
    @Shadow private DisconnectionInfo info;

    @Override
    public Screen getParentScreen()
    {
        return this.parent;
    }

    @Override
    public String getReason()
    {
        return ((DisconnectedScreen) (Object) this).getTitle().getString();
    }

    @Override
    public Text getMessage()
    {
        return this.info.reason();
    }

    @Override
    public List<String> getMultilineMessage()
    {
        return Arrays.asList(this.getMessage().getString().split("\\R", -1));
    }
}
