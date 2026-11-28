package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.api.cache.SettingCache;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.client.hud.HUD;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.awt.Color;
import java.util.regex.Pattern;

/**
 * 1.21.11 replaced FontRenderer's mutable glyph loop with TextRenderer's
 * immutable Style pipeline. The legacy hooks are preserved where the modern
 * renderer exposes an equivalent point:
 * <ul>
 *   <li>HUD shadow offset -> x/y arguments of TextRenderer.draw(String,...),</li>
 *   <li>custom hex codes -> vanilla hex style codes,</li>
 *   <li>{@code-section sign z}/{@code-section sign +/-} rainbow -> Style color redirect,</li>
 *   <li>width measurement -> stripped text argument of getWidth(String).</li>
 * </ul>
 * The legacy per-glyph position driven gradient is approximated with the
 * draw's origin because 1.21.11 no longer exposes posX/posY on TextRenderer.
 */
@Mixin(TextRenderer.class)
public abstract class MixinFontRenderer
{
    private static final String DRAW =
        "draw(Ljava/lang/String;FFIZLorg/joml/Matrix4f;" +
        "Lnet/minecraft/client/render/VertexConsumerProvider;" +
        "Lnet/minecraft/client/font/TextRenderer$TextLayerType;II)V";

    private static final String GLYPH =
        "method_37297(Lnet/minecraft/client/font/TextRenderer$Drawer;" +
        "[FIFIIILnet/minecraft/text/Style;I)Z";

    private static final SettingCache<Boolean, BooleanSetting, HUD> SHADOW =
        Caches.getSetting(HUD.class, BooleanSetting.class, "Shadow", false);

    private static final Pattern CUSTOM_PATTERN =
        Pattern.compile("(?i)\u00a7Z[0-9A-F]{8}");

    private static final ThreadLocal<Integer> RAINBOW =
        ThreadLocal.withInitial(() -> 0);
    private static final ThreadLocal<Float> RAINBOW_X =
        ThreadLocal.withInitial(() -> 0.0F);
    private static final ThreadLocal<Float> RAINBOW_Y =
        ThreadLocal.withInitial(() -> 0.0F);
    private static final ThreadLocal<Boolean> RAINBOW_SHADOW =
        ThreadLocal.withInitial(() -> false);

    @ModifyVariable(method = DRAW, at = @At("HEAD"),
                    argsOnly = true, index = 1)
    private String filterText(String text)
    {
        RAINBOW.remove();
        RAINBOW_X.remove();
        RAINBOW_Y.remove();
        RAINBOW_SHADOW.remove();
        if (text == null)
        {
            return null;
        }

        String result = CUSTOM_PATTERN.matcher(text).replaceAll(match ->
        {
            String hex = match.group().substring(2);
            StringBuilder builder = new StringBuilder("\u00a7x");
            for (int i = 0; i < 6; i += 2)
            {
                builder.append('\u00a7').append(hex.charAt(i))
                       .append('\u00a7').append(hex.charAt(i + 1));
            }
            return builder.toString();
        });

        int mode = 0;
        for (int i = 0; i + 1 < result.length(); i++)
        {
            if (result.charAt(i) != '\u00a7')
            {
                continue;
            }
            char code = Character.toLowerCase(result.charAt(i + 1));
            if (code == 'z')
            {
                mode = 1;
            }
            else if (code == '+')
            {
                mode = 2;
            }
            else if (code == '-')
            {
                mode = 3;
            }
            else if (code == 'p')
            {
                mode = 0; // Legacy player-face code was a TODO in the archive.
            }
        }

        RAINBOW.set(mode);
        return result.replace("\u00a7z", "")
                     .replace("\u00a7Z", "")
                     .replace("\u00a7+", "")
                     .replace("\u00a7-", "")
                     .replace("\u00a7p", "")
                     .replace("\u00a7P", "");
    }

    @ModifyVariable(method = DRAW, at = @At("HEAD"),
                    argsOnly = true, index = 2)
    private float shadowX(float x)
    {
        RAINBOW_X.set(x);
        return SHADOW.getValue() ? x - 0.4F : x;
    }

    @ModifyVariable(method = DRAW, at = @At("HEAD"),
                    argsOnly = true, index = 3)
    private float shadowY(float y)
    {
        RAINBOW_Y.set(y);
        RAINBOW_SHADOW.set(SHADOW.getValue());
        return SHADOW.getValue() ? y - 0.4F : y;
    }

    @Redirect(
        method = GLYPH,
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/text/Style;withColor(I)" +
                     "Lnet/minecraft/text/Style;"))
    private Style rainbowColor(Style style, int color)
    {
        int mode = RAINBOW.get();
        if (mode == 0)
        {
            return style.withColor(color);
        }

        double position = mode == 3 ? RAINBOW_Y.get() : RAINBOW_X.get();
        int rainbow = Color.HSBtoRGB(
                Managers.COLOR.getHueByPosition(position), 1.0F, 1.0F);
        float divisor = Boolean.TRUE.equals(RAINBOW_SHADOW.get()) ? 4.0F : 1.0F;
        int r = (int) ((rainbow >> 16 & 0xFF) / divisor);
        int g = (int) ((rainbow >> 8 & 0xFF) / divisor);
        int b = (int) ((rainbow & 0xFF) / divisor);
        return style.withColor(r << 16 | g << 8 | b | color & 0xFF000000);
    }

    @ModifyVariable(method = "getWidth(Ljava/lang/String;)I",
                    at = @At("HEAD"), argsOnly = true, index = 1)
    private String measureText(String text)
    {
        return text == null
                ? null
                : CUSTOM_PATTERN.matcher(text).replaceAll(TextColor.AQUA);
    }
}
