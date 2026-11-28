package me.earth.earthhack.impl.modules.render.nametags;

import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.minecraft.DamageUtil;
import me.earth.earthhack.impl.util.render.ColorHelper;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class StackRenderer implements Globals
{
    private static final int LIGHT = 0xF000F0;

    private final ItemStack stack;
    private final List<String> enchantTexts;
    private final boolean damageable;
    private final int color;
    private final float percent;

    public StackRenderer(ItemStack stack, boolean damageable)
    {
        this.damageable = damageable;
        if (stack.isDamageable())
        {
            percent = DamageUtil.getPercent(stack) / 100.0f;
            color = ColorHelper.toColor(percent * 120.0f, 100.0f, 50.0f, 1.0f)
                               .getRGB();
        }
        else
        {
            percent = 100.0f;
            color = 0xFFFFFFFF;
        }

        this.stack = stack;
        ItemEnchantmentsComponent component = stack.get(DataComponentTypes.ENCHANTMENTS);
        List<RegistryEntry<Enchantment>> e = component == null
                ? List.of()
                : new ArrayList<>(component.getEnchantments());
        this.enchantTexts = new ArrayList<>(e.size());
        for (RegistryEntry<Enchantment> enchantment : e)
        {
            enchantTexts.add(getEnchantText(enchantment,
                    component == null ? 0 : component.getLevel(enchantment)));
        }
    }

    public boolean isDamageable()
    {
        return damageable;
    }

    public ItemStack getStack()
    {
        return stack;
    }

    public void renderStack(MatrixStack matrices,
                            VertexConsumerProvider consumers,
                            OrderedRenderCommandQueue queue,
                            int x, int y, int enchHeight)
    {
        int height = enchHeight > 4 ? (enchHeight - 4) * 8 / 2 : 0;
        renderItem(matrices, queue, x, y + height);
        renderEnchants(matrices, consumers, null, x, y - 24, 1.0f);
    }

    public void renderStack2D(DrawContext context,
                              int x, int y, int enchHeight)
    {
        int height = enchHeight > 4 ? (enchHeight - 4) * 8 / 2 : 0;
        context.drawItem(stack, x, y + height);
        context.drawStackOverlay(mc.textRenderer, stack, x, y + height);
        renderEnchants(null, null, context, x, (y * 2) + 5, 0.5f);
    }

    public void renderDurability(MatrixStack matrices,
                                 VertexConsumerProvider consumers,
                                 float x, float y)
    {
        drawText(matrices, consumers, null, ((int) (percent * 100.0f)) + "%",
                x * 2.0f, y, color, 0.5f);
    }

    public void renderDurability2D(DrawContext context, float x, float y)
    {
        context.drawTextWithShadow(mc.textRenderer,
                ((int) (percent * 100.0f)) + "%",
                Math.round(x), Math.round(y), color);
    }

    public void renderText(int y)
    {
        String name = stack.getName().getString();
        drawText(null, null, null, name,
                (float) (-getStringWidth(name) / 2), y, 0xFFFFFFFF, 0.5f);
    }

    public void renderText(MatrixStack matrices,
                           VertexConsumerProvider consumers,
                           float x, float y)
    {
        String name = stack.getName().getString();
        drawText(matrices, consumers, null, name,
                x + (float) (-getStringWidth(name) / 2), y, 0xFFFFFFFF, 0.5f);
    }

    public void renderText2D(DrawContext context, float x, float y)
    {
        String name = getName();
        context.drawTextWithShadow(mc.textRenderer, name,
                Math.round(x - getStringWidth(name) / 2.0f),
                Math.round(y), 0xFFFFFFFF);
    }

    private void renderItem(MatrixStack matrices,
                            OrderedRenderCommandQueue queue,
                            int x, int y)
    {
        if (stack.isEmpty())
        {
            return;
        }

        matrices.push();
        matrices.translate(x + 8.0F, y + 8.0F, 150.0F);
        matrices.scale(16.0F, -16.0F, 16.0F);

        ItemRenderState state = new ItemRenderState();
        mc.getItemModelManager().updateForLivingEntity(
                state, stack, ItemDisplayContext.GUI, mc.player);
        state.render(matrices, queue, LIGHT,
                OverlayTexture.DEFAULT_UV, 0);
        matrices.pop();
    }

    private void renderEnchants(MatrixStack matrices,
                                VertexConsumerProvider consumers,
                                DrawContext context,
                                int xOffset, int yOffset, float scale)
    {
        for (String enchantment : enchantTexts)
        {
            if (enchantment != null)
            {
                drawText(matrices, consumers, context, enchantment,
                        xOffset * 2.0f, yOffset, 0xFFFFFFFF, scale);
                yOffset += 8;
            }
        }

        if (stack.getItem() == Items.GOLDEN_APPLE && isEnchanted())
        {
            drawText(matrices, consumers, context, TextColor.RED + "God",
                    xOffset * 2.0f, yOffset, 0xFFC34D41, scale);
        }
    }

    private boolean isEnchanted()
    {
        ItemEnchantmentsComponent component =
                stack.get(DataComponentTypes.ENCHANTMENTS);
        return component != null && !component.isEmpty();
    }

    private void drawText(MatrixStack matrices,
                          VertexConsumerProvider consumers,
                          DrawContext context,
                          String text, float x, float y, int color,
                          float scale)
    {
        if (context != null)
        {
            context.drawTextWithShadow(mc.textRenderer, text,
                    Math.round(x), Math.round(y), color);
            return;
        }

        if (matrices == null || consumers == null)
        {
            Managers.TEXT.drawStringWithShadow(text, x, y, color);
            return;
        }

        matrices.push();
        matrices.scale(scale, scale, scale);
        mc.textRenderer.draw(text, x / scale, y / scale, color, true,
                matrices.peek().getPositionMatrix(), consumers,
                TextRenderer.TextLayerType.NORMAL, 0, LIGHT);
        matrices.pop();
    }

    private static String getName()
    {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc == null || mc.player == null
                ? "" : mc.player.getName().getString();
    }

    private static int getStringWidth(String text)
    {
        TextRenderer renderer = MinecraftClient.getInstance().textRenderer;
        return renderer.getWidth(text);
    }

    private String getEnchantText(RegistryEntry<Enchantment> ench, int lvl)
    {
        Identifier resource = mc.world == null ? null
                : mc.world.getRegistryManager()
                    .getOrThrow(RegistryKeys.ENCHANTMENT).getId(ench.value());
        String name = resource == null
                ? Enchantment.getName(ench, lvl).getString()
                : resource.getPath();
        int lvlOffset = lvl > 1 ? 12 : 13;

        if (name.length() > lvlOffset)
        {
            name = name.substring(10, lvlOffset);
        }

        if (lvl > 1)
        {
            name += lvl;
        }

        return name.length() < 2 ? name : TextUtil.capitalize(name);
    }

}
