package me.earth.earthhack.impl.core.mixins.gui.util;

import me.earth.earthhack.impl.core.ducks.util.IContainer;
import net.minecraft.screen.ScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ScreenHandler.class)
public abstract class MixinContainer implements IContainer
{
    /** Legacy transactionID -> 1.21.11 revision (both count sync changes). */
    @Accessor(value = "revision")
    public abstract int getRevision();

    @Accessor(value = "revision")
    public abstract void setRevision(int revision);

    @Override
    public void setTransactionID(short id)
    {
        this.setRevision(id);
    }

    @Override
    public short getTransactionID()
    {
        return (short) this.getRevision();
    }

}
