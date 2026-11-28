package me.earth.earthhack.impl.modules.render.penis;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.ColorSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.awt.*;

public class Penis extends Module {
    protected final Setting<Float> selfLength =
            register(new NumberSetting<>("SelfLength", 0.8f, 0.1f, 2.0f));
    protected final Setting<Float> friendLength =
            register(new NumberSetting<>("FriendLength", 0.8f, 0.1f, 2.0f));
    protected final Setting<Float> enemyLength =
            register(new NumberSetting<>("EnemyLength", 0.4f, 0.1f, 2.0f));
    protected final Setting<Boolean> uncircumcised =
            register(new BooleanSetting("Uncircumcised", false));
    public final Setting<Color> selfShaftColor =
            register(new ColorSetting("SelfShaftColor", new Color(95, 67, 63, 255)));
    public final Setting<Color> selfTipColor =
            register(new ColorSetting("SelfTipColor", new Color(160, 99, 98, 255)));
    public final Setting<Color> friendShaftColor =
            register(new ColorSetting("FriendShaftColor", new Color(95, 67, 63, 255)));
    public final Setting<Color> friendTipColor =
            register(new ColorSetting("FriendTipColor", new Color(160, 99, 98, 255)));
    public final Setting<Color> enemyShaftColor =
            register(new ColorSetting("EnemyShaftColor", new Color(95, 67, 63, 255)));
    public final Setting<Color> enemyTipColor =
            register(new ColorSetting("EnemyTipColor", new Color(160, 99, 98, 255)));

    public Penis() {
        super("Penis", Category.Render);
        this.listeners.add(new ListenerRender(this));
        this.setData(new PenisData(this));
    }

    protected void onRender3D(Render3DEvent event) {
        if (mc.world == null || mc.player == null) {
            return;
        }
        MatrixStack matrices = event.matrices();
        VertexConsumer consumer = RenderAdapter.filled();
        for (final PlayerEntity player : mc.world.getPlayers()) {
            if (player == null || player.isRemoved()) {
                continue;
            }
            final Vec3d pos = Interpolation.interpolateEntity(player);
            drawPenis(matrices, consumer, player, pos.x, pos.y, pos.z);
        }
    }

    protected void drawPenis(MatrixStack matrices, VertexConsumer consumer,
                             PlayerEntity player, double x, double y, double z) {
        final float length = player == mc.player ? selfLength.getValue()
                : (Managers.FRIENDS.contains(player)
                    ? friendLength.getValue() : enemyLength.getValue());
        final Color shaftColor = player == mc.player ? selfShaftColor.getValue()
                : (Managers.FRIENDS.contains(player)
                    ? friendShaftColor.getValue() : enemyShaftColor.getValue());
        final Color tipColor = player == mc.player ? selfTipColor.getValue()
                : (Managers.FRIENDS.contains(player)
                    ? friendTipColor.getValue() : enemyTipColor.getValue());

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(new Quaternionf().setAngleAxis(
                (float) -Math.toRadians(player.getYaw()), 0.0F, 1.0F, 0.0F));
        matrices.translate(-x, -y, -z);
        matrices.translate(x,
                y + player.getHeight() / 2.0F - 0.22499999403953552, z);

        int shaft = shaftColor.getRGB();
        matrices.translate(0.0F, 0.0F, 0.07500000298023224F);
        drawCylinder(matrices, consumer, 0.1F, 0.11F, length, 25, 20, shaft);
        matrices.translate(0.0F, 0.0F, 0.02500000298023223F);
        matrices.translate(-0.09000000074505805F, 0.0F, 0.0F);
        drawSphere(matrices, consumer, 0.14F, 10, 20, shaft);
        matrices.translate(0.16000000149011612F, 0.0F, 0.0F);
        drawSphere(matrices, consumer, 0.14F, 10, 20, shaft);
        matrices.translate(-0.07000000074505806F, 0.0F,
                length - (uncircumcised.getValue() ? 0.15F : 0.0F));
        drawSphere(matrices, consumer, 0.13F, 15, 20, tipColor.getRGB());
        matrices.pop();
    }

    private void drawCylinder(MatrixStack matrices, VertexConsumer consumer,
                              float bottomRadius, float topRadius, float height,
                              int slices, int stacks, int color)
    {
        MatrixStack.Entry entry = matrices.peek();
        for (int stack = 0; stack < stacks; stack++) {
            float y0 = height * ((float) stack / stacks - 0.5F);
            float y1 = height * ((float) (stack + 1) / stacks - 0.5F);
            float r0 = bottomRadius + (topRadius - bottomRadius) * (float) stack / stacks;
            float r1 = bottomRadius + (topRadius - bottomRadius) * (float) (stack + 1) / stacks;
            for (int slice = 0; slice < slices; slice++) {
                double a = slice * 2.0 * Math.PI / slices;
                double b = (slice + 1) * 2.0 * Math.PI / slices;
                quad(consumer, entry,
                        Math.cos(a) * r0, y0, Math.sin(a) * r0,
                        Math.cos(b) * r0, y0, Math.sin(b) * r0,
                        Math.cos(b) * r1, y1, Math.sin(b) * r1,
                        Math.cos(a) * r1, y1, Math.sin(a) * r1,
                        color);
            }
        }
    }

    private void drawSphere(MatrixStack matrices, VertexConsumer consumer,
                            float radius, int slices, int stacks, int color)
    {
        MatrixStack.Entry entry = matrices.peek();
        for (int stack = 0; stack < stacks; stack++) {
            double phi0 = Math.PI * stack / stacks;
            double phi1 = Math.PI * (stack + 1) / stacks;
            float r0 = (float) (Math.sin(phi0) * radius);
            float r1 = (float) (Math.sin(phi1) * radius);
            float y0 = (float) (Math.cos(phi0) * radius);
            float y1 = (float) (Math.cos(phi1) * radius);
            for (int slice = 0; slice < slices; slice++) {
                double a = slice * 2.0 * Math.PI / slices;
                double b = (slice + 1) * 2.0 * Math.PI / slices;
                quad(consumer, entry,
                        Math.cos(a) * r0, y0, Math.sin(a) * r0,
                        Math.cos(b) * r0, y0, Math.sin(b) * r0,
                        Math.cos(b) * r1, y1, Math.sin(b) * r1,
                        Math.cos(a) * r1, y1, Math.sin(a) * r1,
                        color);
            }
        }
    }

    private void quad(VertexConsumer consumer, MatrixStack.Entry entry,
                      double x1, double y1, double z1,
                      double x2, double y2, double z2,
                      double x3, double y3, double z3,
                      double x4, double y4, double z4, int color)
    {
        consumer.vertex(entry, (float) x1, (float) y1, (float) z1).color(color);
        consumer.vertex(entry, (float) x2, (float) y2, (float) z2).color(color);
        consumer.vertex(entry, (float) x3, (float) y3, (float) z3).color(color);
        consumer.vertex(entry, (float) x4, (float) y4, (float) z4).color(color);
    }
}
