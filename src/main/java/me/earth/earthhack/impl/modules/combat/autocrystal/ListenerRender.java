package me.earth.earthhack.impl.modules.combat.autocrystal;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.managers.render.TextRenderer;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.RenderDamage;
import me.earth.earthhack.impl.modules.combat.autocrystal.modes.RenderDamagePos;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.MotionTracker;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import me.earth.earthhack.impl.util.render.mutables.BBRender;
import me.earth.earthhack.impl.util.render.mutables.MutableBB;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

final class ListenerRender extends ModuleListener<AutoCrystal, Render3DEvent> {
    private final Map<BlockPos, Long> fadeList = new HashMap<>();
    private static final Identifier CRYSTAL_LOCATION = Identifier.of("earthhack:textures/client/crystal.png");
    private final MutableBB bb = new MutableBB();

    public ListenerRender(AutoCrystal module) {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event) {
        RenderDamagePos mode = module.renderDamage.getValue();

        if (module.render.getValue()
                && module.box.getValue()
                && module.fade.getValue()
                && !module.isPingBypass()) {
            for (Map.Entry<BlockPos, Long> set : fadeList.entrySet()) {
                if (module.getRenderPos() == set.getKey()) {
                    continue;
                }

                final Color boxColor = module.boxColor.getValue();
                final Color outlineColor = module.outLine.getValue();
                final float maxBoxAlpha = boxColor.getAlpha();
                final float maxOutlineAlpha = outlineColor.getAlpha();
                final float alphaBoxAmount = maxBoxAlpha / module.fadeTime.getValue();
                final float alphaOutlineAmount = maxOutlineAlpha / module.fadeTime.getValue();
                final int fadeBoxAlpha = MathHelper.clamp((int) (alphaBoxAmount * (set.getValue() + module.fadeTime.getValue() - System.currentTimeMillis())), 0, (int) maxBoxAlpha);
                final int fadeOutlineAlpha = MathHelper.clamp((int) (alphaOutlineAmount * (set.getValue() + module.fadeTime.getValue() - System.currentTimeMillis())), 0, (int) maxOutlineAlpha);

                RenderUtil.renderBox(
                    Interpolation.interpolatePos(set.getKey(), 1.0f),
                    new Color(boxColor.getRed(), boxColor.getGreen(), boxColor.getBlue(), fadeBoxAlpha),
                    new Color(outlineColor.getRed(), outlineColor.getGreen(), outlineColor.getBlue(), fadeOutlineAlpha),
                    1.5f);
            }
        }

        BlockPos pos;
        if (module.render.getValue() && !module.isPingBypass() && (pos = module.getRenderPos()) != null) {
            if ((module.fadeComp.getValue() || !module.fade.getValue()) && module.box.getValue()) {
                BlockPos slide;
                if (module.slide.getValue() && (slide = module.slidePos) != null) {
                    double factor = module.slideTimer.getTime() / Math.max(1.0, module.slideTime.getValue());
                    if (factor >= 1.0) {
                        renderBoxMutable(pos);
                        if (mode != RenderDamagePos.None) {
                            renderDamage(event, pos);
                        }
                    } else {
                        double x = slide.getX() + (pos.getX() - slide.getX()) * factor;
                        double y = slide.getY() + (pos.getY() - slide.getY()) * factor;
                        double z = slide.getZ() + (pos.getZ() - slide.getZ()) * factor;
                        bb.setBB(
                            x,
                            y,
                            z,
                            x + 1,
                            y + 1,
                            z + 1
                        );
                        Interpolation.interpolateMutable(bb);
                        BBRender.renderBox(bb, module.boxColor.getValue(), module.outLine.getValue(), 1.5f);
                        if (mode != RenderDamagePos.None) {
                            renderDamage(event, x + 0.5, y, z + 0.5);
                        }
                    }
                } else {
                    if (module.zoom.getValue()) {
                        double grow = (module.zoomOffset.getValue() - Math.signum(module.zoomOffset.getValue()) * module.zoomTimer.getTime() / Math.max(1.0, module.zoomTime.getValue())) / 2.0;
                        if (module.zoomOffset.getValue() <= 0.0 && grow >= 0.0 || module.zoomOffset.getValue() > 0.0 && grow <= 0.0) {
                            renderBoxMutable(pos);
                        } else {
                            bb.setFromBlockPos(pos);
                            bb.growMutable(grow, grow, grow);
                            Interpolation.interpolateMutable(bb);
                            BBRender.renderBox(bb, module.boxColor.getValue(), module.outLine.getValue(), 1.5f);
                        }
                    } else {
                        renderBoxMutable(pos);
                    }

                    if (mode != RenderDamagePos.None) {
                        renderDamage(event, pos);
                    }
                }
            }

            if (module.fade.getValue()) {
                fadeList.put(pos, System.currentTimeMillis());
            }
        }

        fadeList.entrySet().removeIf(e ->
                e.getValue() + module.fadeTime.getValue()
                        < System.currentTimeMillis());

        if (module.renderExtrapolation.getValue())
        {
            for (PlayerEntity player : new java.util.ArrayList<net.minecraft.entity.player.PlayerEntity>(mc.world.getPlayers()))
            {
                MotionTracker tracker;
                if (player == null
                    || EntityUtil.isDead(player)
                    || RenderUtil.getEntity().squaredDistanceTo(player) > 200
                    || !RenderUtil.isInFrustum(player.getBoundingBox())
                    || player.equals(RotationUtil.getRotationPlayer())
                    || (tracker = module.extrapolationHelper
                                        .getTrackerFromEntity(player)) == null
                    || !tracker.active)
                {
                    continue;
                }

                Vec3d interpolation = Interpolation.interpolateEntity(player);
                double x = interpolation.x;
                double y = interpolation.y;
                double z = interpolation.z;

                double tX = tracker.getX() - Interpolation.getRenderPosX();
                double tY = tracker.getY() - Interpolation.getRenderPosY();
                double tZ = tracker.getZ() - Interpolation.getRenderPosZ();

                int color = Managers.FRIENDS.contains(player)
                        ? new Color(0.33333334f, 0.78431374f, 0.55f).getRGB()
                        : 0xFFFFFFFF;

                RenderUtil.startRender();
                VertexConsumer consumer = RenderAdapter.lines(1.5f, true);
                MatrixStack.Entry entry = event.matrices().peek();
                RenderAdapter.line(consumer, entry, tX, tY, tZ, x, y, z,
                        color, 1.5f);
                RenderUtil.endRender();
            }
        }
    }

    private void renderBoxMutable(BlockPos pos) {
        bb.setFromBlockPos(pos);
        Interpolation.interpolateMutable(bb);
        BBRender.renderBox(
            bb,
            module.boxColor.getValue(),
            module.outLine.getValue(),
            1.5f);
    }

    private void renderDamage(Render3DEvent event, BlockPos pos) {
        double x = pos.getX() + 0.5;
        double y = pos.getY();
        double z = pos.getZ() + 0.5;
        renderDamage(event, x, y, z);
    }

    private void renderDamage(Render3DEvent event, double x, double yIn, double z) {
        double y = yIn + (module.renderDamage.getValue() == RenderDamagePos.OnTop ? 1.35 : 0.5);
        String text = module.damage;
        MatrixStack matrices = event.matrices();
        VertexConsumerProvider consumers = event.consumers();
        matrices.push();

        float scale = 0.016666668f * (module.renderMode.getValue() == RenderDamage.Indicator ? 0.95f : 1.3f);
        matrices.translate(x - Interpolation.getRenderPosX(),
                y - Interpolation.getRenderPosY(),
                z - Interpolation.getRenderPosZ());

        rotate(matrices, -mc.player.getYaw(), 0.0f, 1.0f, 0.0f);
        float xRot = mc.options.getPerspective().isFrontView() ? -1.0f : 1.0f;
        rotate(matrices, mc.player.getPitch() * xRot, 1.0f, 0.0f, 0.0f);
        matrices.scale(-scale, -scale, scale);

        int distance = (int) Math.sqrt(mc.player.squaredDistanceTo(new Vec3d(x, y, z)));
        float scaleD = (distance / 2.0f) / (2.0f + (2.0f - 1));
        if (scaleD < 1.0f) {
            scaleD = 1;
        }

        matrices.scale(scaleD, scaleD, scaleD);
        TextRenderer m = Managers.TEXT;
        matrices.translate(-(m.getStringWidth(text) / 2.0), 0, 0);
        if (module.renderMode.getValue() == RenderDamage.Indicator) {
            Color clr = module.indicatorColor.getValue();
            float width = m.getStringWidth(text) / 2.0f;
            drawCircleOutline(matrices, width, 0.0f, 22.0f,
                    new Color(5, 5, 5, clr.getAlpha()).getRGB(), 5.0f);
            drawFilledCircle(matrices, width, 0.0f, 22.0f, clr.getRGB());
            drawText(matrices, consumers, text, 0.0f, 6.0f,
                    new Color(255, 255, 255).getRGB(), false);
            drawCrystalIcon(matrices, width - 10.0f, -17.0f);
        } else {
            drawText(matrices, consumers, text, 0.0f, 0.0f,
                    new Color(255, 255, 255).getRGB(), true);
        }
        matrices.pop();
    }

    private static void drawText(MatrixStack matrices,
                                 VertexConsumerProvider consumers,
                                 String text, float x, float y,
                                 int color, boolean shadow)
    {
        mc.textRenderer.draw(text, x, y, color, shadow,
                matrices.peek().getPositionMatrix(), consumers,
                TextLayerType.NORMAL, 0, 0xF000F0);
    }

    private static void drawCircleOutline(MatrixStack matrices,
                                          float x, float y, float radius,
                                          int color, float width)
    {
        VertexConsumer consumer = RenderAdapter.lines(width, true);
        MatrixStack.Entry entry = matrices.peek();
        double previousX = x + Math.sin(0.0) * radius;
        double previousY = y + Math.cos(0.0) * radius;
        for (int i = 1; i <= 360; ++i)
        {
            double angle = i * Math.PI / 180.0;
            double currentX = x + Math.sin(angle) * radius;
            double currentY = y + Math.cos(angle) * radius;
            RenderAdapter.line(consumer, entry, previousX, previousY, 0.0,
                    currentX, currentY, 0.0, color, width);
            previousX = currentX;
            previousY = currentY;
        }
    }

    private static void drawFilledCircle(MatrixStack matrices,
                                         float x, float y, float radius,
                                         int color)
    {
        VertexConsumer consumer = RenderAdapter.filled();
        MatrixStack.Entry entry = matrices.peek();
        int minY = Math.round(y - radius);
        int maxY = Math.round(y + radius);
        for (int row = minY; row <= maxY; row++)
        {
            double dy = row - y;
            double span = Math.sqrt(Math.max(0.0, radius * radius - dy * dy));
            RenderAdapter.quad(consumer, entry,
                    x - span, row, 0.0,
                    x - span, row + 1, 0.0,
                    x + span, row + 1, 0.0,
                    x + span, row, 0.0,
                    color);
        }
    }

    private static void drawCrystalIcon(MatrixStack matrices,
                                        float x, float y)
    {
        VertexConsumer consumer = RenderAdapter.entity(CRYSTAL_LOCATION);
        MatrixStack.Entry entry = matrices.peek();
        iconVertex(consumer, entry, x, y, 0.0f, 0.0f);
        iconVertex(consumer, entry, x, y + 22.0f, 0.0f, 1.0f);
        iconVertex(consumer, entry, x + 22.0f, y + 22.0f, 1.0f, 1.0f);
        iconVertex(consumer, entry, x + 22.0f, y, 1.0f, 0.0f);
    }

    private static void iconVertex(VertexConsumer consumer,
                                   MatrixStack.Entry entry,
                                   float x, float y, float u, float v)
    {
        consumer.vertex(entry, x, y, 0.0f)
                .texture(u, v)
                .color(0xFFFFFFFF)
                .overlay(0, 0)
                .light(0xF000F0)
                .normal(entry, 0.0f, 0.0f, 1.0f);
    }

    private static void rotate(MatrixStack matrices, float degrees,
                               float x, float y, float z)
    {
        matrices.multiply(new Quaternionf().setAngleAxis(
                (float) Math.toRadians(degrees), x, y, z));
    }

}
