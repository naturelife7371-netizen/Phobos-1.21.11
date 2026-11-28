package me.earth.earthhack.impl.core.mixins.util;

import me.earth.earthhack.impl.core.ducks.util.IStyle;
import net.minecraft.text.Style;
import net.minecraft.text.ClickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@Mixin(Style.class)
public abstract class MixinStyle implements IStyle
{
    private ClickEvent rightClickEvent;
    private ClickEvent middleClickEvent;

    private Supplier<String> leftSupplier;
    private Supplier<String> rightSupplier;
    private Supplier<String> middleSupplier;

    @Override
    public void setRightClickEvent(ClickEvent event)
    {
        this.rightClickEvent = event;
    }

    @Override
    public ClickEvent getRightClickEvent()
    {
        return rightClickEvent;
    }

    @Override
    public void setMiddleClickEvent(ClickEvent event)
    {
        this.middleClickEvent = event;
    }

    @Override
    public ClickEvent getMiddleClickEvent()
    {
        return middleClickEvent;
    }

    @Override
    public void setSuppliedInsertion(Supplier<String> insertion)
    {
        this.leftSupplier = insertion;
    }

    @Override
    public void setRightInsertion(Supplier<String> rightInsertion)
    {
        this.rightSupplier = rightInsertion;
    }

    @Override
    public void setMiddleInsertion(Supplier<String> middleInsertion)
    {
        this.middleSupplier = middleInsertion;
    }

    @Override
    public String getRightInsertion()
    {
        return rightSupplier == null ? null : rightSupplier.get();
    }

    @Override
    public String getMiddleInsertion()
    {
        return middleSupplier == null ? null : middleSupplier.get();
    }

    @Inject(
        method = {
            "withColor(Lnet/minecraft/text/TextColor;)Lnet/minecraft/text/Style;",
            "withColor(Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/Style;",
            "withColor(I)Lnet/minecraft/text/Style;",
            "withShadowColor(I)Lnet/minecraft/text/Style;",
            "withoutShadow()Lnet/minecraft/text/Style;",
            "withBold(Ljava/lang/Boolean;)Lnet/minecraft/text/Style;",
            "withItalic(Ljava/lang/Boolean;)Lnet/minecraft/text/Style;",
            "withUnderline(Ljava/lang/Boolean;)Lnet/minecraft/text/Style;",
            "withStrikethrough(Ljava/lang/Boolean;)Lnet/minecraft/text/Style;",
            "withObfuscated(Ljava/lang/Boolean;)Lnet/minecraft/text/Style;",
            "withClickEvent(Lnet/minecraft/text/ClickEvent;)Lnet/minecraft/text/Style;",
            "withHoverEvent(Lnet/minecraft/text/HoverEvent;)Lnet/minecraft/text/Style;",
            "withInsertion(Ljava/lang/String;)Lnet/minecraft/text/Style;",
            "withFont(Lnet/minecraft/text/StyleSpriteSource;)Lnet/minecraft/text/Style;",
            "withFormatting(Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/Style;",
            "withFormatting([Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/Style;",
            "withExclusiveFormatting(Lnet/minecraft/util/Formatting;)Lnet/minecraft/text/Style;",
            "withParent(Lnet/minecraft/text/Style;)Lnet/minecraft/text/Style;"
        },
        at = @At("RETURN"))
    public void copyDucksHook(CallbackInfoReturnable<Style> info)
    {
        copyDucks((IStyle) (Object) info.getReturnValue());
    }

    @Inject(
        method = "getInsertion",
        at = @At("HEAD"),
        cancellable = true)
    public void getInsertionHook(CallbackInfoReturnable<String> info)
    {
        if (leftSupplier != null)
        {
            info.setReturnValue(leftSupplier.get());
        }
    }

    private void copyDucks(IStyle style)
    {
        style.setMiddleInsertion(this.middleSupplier);
        style.setRightInsertion(this.rightSupplier);
        style.setSuppliedInsertion(this.leftSupplier);
        style.setMiddleClickEvent(this.middleClickEvent);
        style.setRightClickEvent(this.rightClickEvent);
    }

}
