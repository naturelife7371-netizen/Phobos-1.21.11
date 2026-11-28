package me.earth.earthhack.impl.modules.render.skeleton;

import me.earth.earthhack.api.cache.ModuleCache;
import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.Caches;
import me.earth.earthhack.impl.modules.combat.killaura.KillAura;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.awt.Color;
import java.util.List;

final class ListenerRender extends ModuleListener<Skeleton, Render3DEvent>
{
    private static final ModuleCache<KillAura> KILL_AURA =
            Caches.getModule(KillAura.class);

    public ListenerRender(Skeleton module)
    {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event)
    {
        if (mc.world == null || mc.player == null) {
            return;
        }

        MatrixStack matrices = event.matrices();
        VertexConsumer consumer = event.consumers().getBuffer(
                RenderLayers.linesTranslucent());

        List<? extends PlayerEntity> playerEntities = mc.world.getPlayers();
        Entity renderEntity = RenderUtil.getEntity();
        module.rotations.keySet().removeIf(player -> player == null
                || !playerEntities.contains(player)
                || player.equals(renderEntity)
                || player.isSleeping()
                || EntityUtil.isDead(player));

        for (PlayerEntity player : playerEntities)
        {
            float[][] rotations = module.rotations.get(player);
            if (rotations == null)
            {
                continue;
            }

            matrices.push();
            final int color;
            if (Managers.FRIENDS.contains(player.getName().getString()))
            {
                color = module.friendColor.getValue().getRGB();
            }
            else
            {
                PlayerEntity autoCrystal = Managers.TARGET.getAutoCrystal();
                Entity killAuraTarget = KILL_AURA
                        .returnIfPresent(KillAura::getTarget, null);
                Color target = player.equals(autoCrystal)
                        || player.equals(killAuraTarget)
                        ? module.targetColor.getValue()
                        : module.color.getValue();
                color = target.getRGB();
            }

            Vec3d interpolation = Interpolation.interpolateEntity(player);
            matrices.translate(interpolation.x, interpolation.y, interpolation.z);
            rotate(matrices, -player.bodyYaw, 0.0F, 1.0F, 0.0F);
            matrices.translate(0.0F, 0.0F,
                    player.isSneaking() ? -0.235F : 0.0F);
            float sneak = player.isSneaking() ? 0.6F : 0.75F;

            // left leg
            matrices.push();
            matrices.translate(-0.125F, sneak, 0.0F);
            rotateLeg(matrices, rotations[3]);
            line(matrices, consumer, 0.0F, 0.0F, 0.0F,
                    0.0F, -sneak, 0.0F, color);
            matrices.pop();

            // right leg
            matrices.push();
            matrices.translate(0.125F, sneak, 0.0F);
            rotateLeg(matrices, rotations[4]);
            line(matrices, consumer, 0.0F, 0.0F, 0.0F,
                    0.0F, -sneak, 0.0F, color);
            matrices.pop();

            matrices.translate(0.0F, 0.0F,
                    player.isSneaking() ? 0.25F : 0.0F);
            double sneakOffset = player.isSneaking() ? -0.05F : 0.0F;
            matrices.translate(0.0F, (float) sneakOffset,
                    player.isSneaking() ? -0.01725F : 0.0F);

            // left arm
            matrices.push();
            matrices.translate(-0.375F, sneak + 0.55F, 0.0F);
            rotateArm(matrices, rotations[1]);
            line(matrices, consumer, 0.0F, 0.0F, 0.0F,
                    0.0F, -0.5F, 0.0F, color);
            matrices.pop();

            // right arm
            matrices.push();
            matrices.translate(0.375F, sneak + 0.55F, 0.0F);
            rotateArm(matrices, rotations[2]);
            line(matrices, consumer, 0.0F, 0.0F, 0.0F,
                    0.0F, -0.5F, 0.0F, color);
            matrices.pop();

            // head
            matrices.push();
            matrices.translate(0.0F, sneak + 0.55F, 0.0F);
            if (rotations[0][0] != 0.0F)
            {
                rotate(matrices, rotations[0][0] * 57.295776F,
                        1.0F, 0.0F, 0.0F);
            }
            line(matrices, consumer, 0.0F, 0.0F, 0.0F,
                    0.0F, 0.3F, 0.0F, color);
            matrices.pop();

            rotate(matrices, player.isSneaking() ? 25.0F : 0.0F,
                    1.0F, 0.0F, 0.0F);
            sneakOffset = player.isSneaking() ? -0.16175F : 0.0F;
            matrices.translate(0.0F, (float) sneakOffset,
                    player.isSneaking() ? -0.48025F : 0.0F);

            matrices.push();
            matrices.translate(0.0F, sneak, 0.0F);
            line(matrices, consumer, -0.125F, 0.0F, 0.0F,
                    0.125F, 0.0F, 0.0F, color);
            matrices.pop();

            matrices.push();
            matrices.translate(0.0F, sneak, 0.0F);
            line(matrices, consumer, 0.0F, 0.0F, 0.0F,
                    0.0F, 0.55F, 0.0F, color);
            matrices.pop();

            matrices.push();
            matrices.translate(0.0F, sneak + 0.55F, 0.0F);
            line(matrices, consumer, -0.375F, 0.0F, 0.0F,
                    0.375F, 0.0F, 0.0F, color);
            matrices.pop();

            matrices.pop();
        }
    }

    private static void rotateLeg(MatrixStack matrices, float[] rotation)
    {
        if (rotation[0] != 0.0F)
        {
            rotate(matrices, rotation[0] * 57.295776F, 1.0F, 0.0F, 0.0F);
        }
        if (rotation[1] != 0.0F)
        {
            rotate(matrices, rotation[1] * 57.295776F, 0.0F, 1.0F, 0.0F);
        }
        if (rotation[2] != 0.0F)
        {
            rotate(matrices, rotation[2] * 57.295776F, 0.0F, 0.0F, 1.0F);
        }
    }

    private static void rotateArm(MatrixStack matrices, float[] rotation)
    {
        if (rotation[0] != 0.0F)
        {
            rotate(matrices, rotation[0] * 57.295776F, 1.0F, 0.0F, 0.0F);
        }
        if (rotation[1] != 0.0F)
        {
            rotate(matrices, rotation[1] * 57.295776F, 0.0F, 1.0F, 0.0F);
        }
        if (rotation[2] != 0.0F)
        {
            rotate(matrices, -rotation[2] * 57.295776F, 0.0F, 0.0F, 1.0F);
        }
    }

    private static void rotate(MatrixStack matrices, float degrees,
                               float x, float y, float z)
    {
        matrices.multiply(new Quaternionf().setAngleAxis(
                (float) Math.toRadians(degrees), x, y, z));
    }

    private static void line(MatrixStack matrices, VertexConsumer consumer,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2, int color)
    {
        MatrixStack.Entry entry = matrices.peek();
        RenderAdapter.lineVertex(consumer, entry, x1, y1, z1, color, 1.0F);
        RenderAdapter.lineVertex(consumer, entry, x2, y2, z2, color, 1.0F);
    }
}
