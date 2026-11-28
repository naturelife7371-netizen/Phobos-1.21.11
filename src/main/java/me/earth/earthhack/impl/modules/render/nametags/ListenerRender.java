package me.earth.earthhack.impl.modules.render.nametags;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

final class ListenerRender extends ModuleListener<Nametags, Render3DEvent>
{
    private int xOffset;
    private int maxEnchHeight;
    private boolean renderDurability;

    public ListenerRender(Nametags module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (module.twoD.getValue())
        {
            return;
        }

        if (mc.world == null || mc.player == null)
        {
            return;
        }

        module.updateNametags();
        Entity renderEntity = RenderUtil.getEntity();
        if (renderEntity == null)
        {
            return;
        }

        Vec3d interp = Interpolation.interpolateEntity(renderEntity);
        Nametag.isRendering = true;
        try
        {
            for (Nametag nametag : module.nametags)
            {
            if (nametag.player.isRemoved()
                    || nametag.player.isInvisible()
                        && !module.invisibles.getValue()
                    || module.withDistance.getValue()
                        && renderEntity.squaredDistanceTo(nametag.player)
                            > MathUtil.square(module.distance.getValue())
                    || module.fov.getValue()
                        && !RotationUtil.inFov(nametag.player)
                        && (!module.close.getValue()
                            || renderEntity.squaredDistanceTo(nametag.player) > 1.0))
            {
                continue;
            }

            Vec3d i = Interpolation.interpolateEntity(nametag.player);
            renderNametag(event, nametag, nametag.player, i.x, i.y, i.z, interp);
        }
            if (module.debug.getValue())
            {
                Frustum frustum = Interpolation.createFrustum(renderEntity);
                for (Entity entity : mc.world.getEntities())
                {
                    if (entity == null
                            || EntityUtil.isDead(entity)
                            || entity instanceof PlayerEntity
                            || entity.isInvisible()
                                && !module.invisibles.getValue()
                            || module.withDistance.getValue()
                                && renderEntity.squaredDistanceTo(entity)
                                    > MathUtil.square(module.distance.getValue())
                            || module.fov.getValue()
                                && !frustum.isVisible(entity.getBoundingBox())
                                && (!module.close.getValue()
                                    || renderEntity.squaredDistanceTo(entity) > 1.0))
                    {
                        continue;
                    }

                    Vec3d i = Interpolation.interpolateEntity(entity);
                    RenderUtil.drawNametag(entity.getId() + "",
                            i.x, i.y, i.z,
                            module.scale.getValue(),
                            0xFFFFFFFF,
                            false);
                }
            }
        }
        finally
        {
            Nametag.isRendering = false;
        }
    }

    private void renderNametag(Render3DEvent event,
                               Nametag nametag,
                               PlayerEntity player,
                               double x, double y, double z,
                               Vec3d mcPlayerInterpolation)
    {
        double yOffset = y + (player.isSneaking() ? 0.5D : 0.7D);
        double xDist = mcPlayerInterpolation.x - x;
        double yDist = mcPlayerInterpolation.y - y;
        double zDist = mcPlayerInterpolation.z - z;
        y = Math.sqrt(xDist * xDist + yDist * yDist + zDist * zDist);

        int nameWidth = nametag.nameWidth / 2;
        double scaling = 0.0018 + module.scale.getValue() * y;
        if (y <= 8.0)
        {
            scaling = 0.0245;
        }

        MatrixStack matrices = event.matrices();
        VertexConsumerProvider consumers = event.consumers();
        matrices.push();
        matrices.translate((float) x, (float) yOffset + 1.4F, (float) z);
        rotate(matrices, -event.camera().getYaw(), 0.0F, 1.0F, 0.0F);
        float xRot = mc.options.getPerspective().isFrontView() ? -1.0F : 1.0F;
        rotate(matrices, event.camera().getPitch() * xRot, 1.0F, 0.0F, 0.0F);
        matrices.scale(-(float) scaling, -(float) scaling, (float) scaling);

        drawBackground(matrices, consumers,
                -nameWidth - 1,
                -Managers.TEXT.getStringHeightI(),
                nameWidth + 2,
                1.0f);

        drawText(matrices, consumers, nametag.nameString,
                -nameWidth,
                -(Managers.TEXT.getStringHeightI() - 1),
                nametag.nameColor);

        xOffset = -nametag.stacks.size() * 8
                    - (nametag.mainHand == null ? 0 : 8);
        maxEnchHeight = nametag.maxEnchHeight;
        renderDurability = nametag.renderDura;
        matrices.push();
        if (nametag.mainHand != null)
        {
            renderStackRenderer(event, nametag.mainHand, true);
        }
        for (StackRenderer sr : nametag.stacks)
        {
            renderStackRenderer(event, sr, false);
        }
        matrices.pop();
        matrices.pop();
    }

    private void renderStackRenderer(Render3DEvent event,
                                     StackRenderer sr, boolean main)
    {
        int fontOffset = module.getFontOffset(maxEnchHeight);
        if (module.armor.getValue())
        {
            sr.renderStack(event.matrices(), event.consumers(),
                    event.context().commandQueue(),
                    xOffset, fontOffset, maxEnchHeight);
            fontOffset -= 32;
        }

        if (module.durability.getValue() && sr.isDamageable())
        {
            sr.renderDurability(event.matrices(), event.consumers(),
                    xOffset, fontOffset);
            fontOffset -= Managers.TEXT.getStringHeightI();
        }
        else if (renderDurability)
        {
            fontOffset -= Managers.TEXT.getStringHeightI();
        }

        if (module.itemStack.getValue() && main)
        {
            sr.renderText(event.matrices(), event.consumers(),
                    0.0f, fontOffset);
        }

        if (module.armor.getValue()
                || module.durability.getValue()
                || sr.isDamageable())
        {
            xOffset += 16;
        }
    }

    private static void drawText(MatrixStack matrices,
                                 VertexConsumerProvider consumers,
                                 String text, float x, float y, int color)
    {
        MinecraftClient.getInstance().textRenderer.draw(text, x, y, color, true,
                matrices.peek().getPositionMatrix(), consumers,
                TextRenderer.TextLayerType.NORMAL, 0, 0xF000F0);
    }

    private static void drawBackground(MatrixStack matrices,
                                       VertexConsumerProvider consumers,
                                       float x, float y, float x1, float y1)
    {
        VertexConsumer consumer = RenderAdapter.filled();
        MatrixStack.Entry entry = matrices.peek();
        RenderAdapter.quad(consumer, entry,
                x, y, 0.0, x, y1, 0.0,
                x1, y1, 0.0, x1, y, 0.0,
                0x55000400);
    }

    private static void rotate(MatrixStack matrices, float degrees,
                               float x, float y, float z)
    {
        matrices.multiply(new Quaternionf().setAngleAxis(
                (float) Math.toRadians(degrees), x, y, z));
    }
}
