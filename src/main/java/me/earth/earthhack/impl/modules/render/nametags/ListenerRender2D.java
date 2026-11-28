package me.earth.earthhack.impl.modules.render.nametags;

import me.earth.earthhack.impl.event.events.render.Render2DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

final class ListenerRender2D extends ModuleListener<Nametags, Render2DEvent>
{
    private int xOffset;
    private int maxEnchHeight;
    private boolean renderDurability;

    public ListenerRender2D(Nametags module)
    {
        super(module, Render2DEvent.class);
    }

    @Override
    public void invoke(Render2DEvent event)
    {
        Entity renderEntity;
        if (!module.twoD.getValue()
                || mc.player == null
                || mc.world == null
                || (renderEntity = RenderUtil.getEntity()) == null)
        {
            return;
        }

        module.updateNametags();
        Nametag.isRendering = true;
        DrawContext context = event.context();
        for (Nametag nametag : module.nametags)
        {
            if (nametag.player.isRemoved()
                    || nametag.player.isInvisible() && !module.invisibles.getValue()
                    || module.withDistance.getValue()
                        && renderEntity.squaredDistanceTo(nametag.player)
                            > MathUtil.square(module.distance.getValue())
                    || module.fov.getValue()
                        && !RenderUtil.isInFrustum(nametag.player.getBoundingBox())
                        && (!module.close.getValue()
                            || mc.player.squaredDistanceTo(nametag.player) > 1.0))
            {
                continue;
            }

            renderNametag(context, event, nametag, nametag.player);
        }
        Nametag.isRendering = false;
    }

    private void renderNametag(DrawContext context,
                               Render2DEvent event,
                               Nametag nametag,
                               PlayerEntity entity)
    {
        Box bb = entity.getBoundingBox();
        Vec3d pos = Interpolation.interpolateEntityNoRenderPos(entity);
        Vec3d bottom = mc.gameRenderer.project(
                new Vec3d(pos.x, pos.y + (bb.minY - entity.getY()), pos.z));
        Vec3d top = mc.gameRenderer.project(
                new Vec3d(pos.x, pos.y + (bb.maxY - entity.getY()), pos.z));

        if (bottom.z < -1.0 || bottom.z > 1.0
                || top.z < -1.0 || top.z > 1.0)
        {
            return;
        }

        float width = event.window().getScaledWidth();
        float height = event.window().getScaledHeight();
        float x1 = ((float) bottom.x * 0.5F + 0.5F) * width;
        float y1 = (-(float) bottom.y * 0.5F + 0.5F) * height;
        float h1 = (-(float) top.y * 0.5F + 0.5F) * height;
        if (x1 < 0.0F || y1 < 0.0F
                || x1 > width || h1 > height)
        {
            return;
        }

        int nameWidth = nametag.nameWidth / 2;
        context.drawTextWithShadow(mc.textRenderer, nametag.nameString,
                Math.round(x1 - nameWidth),
                Math.round(h1 - 3 - mc.textRenderer.fontHeight),
                nametag.nameColor);

        xOffset = -nametag.stacks.size() * 8
                    - (nametag.mainHand == null ? 0 : 8);
        maxEnchHeight = nametag.maxEnchHeight;
        renderDurability = nametag.renderDura;

        if (nametag.mainHand != null)
        {
            renderStackRenderer(context, nametag.mainHand, x1, h1, true);
        }
        for (StackRenderer sr : nametag.stacks)
        {
            renderStackRenderer(context, sr, x1, h1, false);
        }
    }

    private void renderStackRenderer(DrawContext context,
                                     StackRenderer sr,
                                     float x, float y, boolean main)
    {
        int fontOffset = module.getFontOffset(maxEnchHeight);
        if (module.armor.getValue())
        {
            sr.renderStack2D(context, (int) x + xOffset,
                    (int) y + fontOffset, maxEnchHeight);
            fontOffset -= 32;
        }

        if (module.durability.getValue() && sr.isDamageable())
        {
            sr.renderDurability2D(context, x + xOffset,
                    (y * 2.0f) + fontOffset);
            fontOffset -= Managers.TEXT.getStringHeightI();
        }
        else if (renderDurability)
        {
            fontOffset -= Managers.TEXT.getStringHeightI();
        }

        if (module.itemStack.getValue() && main)
        {
            sr.renderText2D(context, x * 2.0f, (y * 2.0f) + fontOffset);
        }

        if (module.armor.getValue()
                || module.durability.getValue()
                || sr.isDamageable())
        {
            xOffset += 16;
        }
    }
}
