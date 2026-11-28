package me.earth.earthhack.impl.modules.render.popchams;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.RenderUtil;
import me.earth.earthhack.impl.util.render.entity.StaticModelPlayer;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.joml.Quaternionf;

import java.awt.*;

final class ListenerRender extends ModuleListener<PopChams, Render3DEvent>
{

    public ListenerRender(PopChams module) {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event) {
        if (mc.world == null || mc.player == null) {
            return;
        }

        for (PopChams.PopData data : module.getPopDataList()) {
            PlayerEntity player = data.getPlayer();
            StaticModelPlayer model = data.getModel();
            if (player == null || model == null) {
                continue;
            }

            double x = data.getX() - RenderAdapter.renderPosX();
            double y = data.getY() - RenderAdapter.renderPosY();
            y += module.yAnimations.getValue() * (System.currentTimeMillis() - data.getTime()) / module.fadeTime.getValue().doubleValue();
            double z = data.getZ() - RenderAdapter.renderPosZ();

            MatrixStack matrices = event.matrices();
            RenderUtil.startRender();
            matrices.push();
            try {
                matrices.translate(x, y, z);
                matrices.multiply(new Quaternionf().setAngleAxis(
                        (float) Math.toRadians(180 - model.getYaw()),
                        0.0F, 1.0F, 0.0F));

                final Color boxColor = module.getColor(data.getPlayer());
                final Color outlineColor = module.getOutlineColor(data.getPlayer());
                final float maxBoxAlpha = boxColor.getAlpha();
                final float maxOutlineAlpha = outlineColor.getAlpha();
                final float alphaBoxAmount = maxBoxAlpha / module.fadeTime.getValue();
                final float alphaOutlineAmount = maxOutlineAlpha / module.fadeTime.getValue();
                final int fadeBoxAlpha = MathHelper.clamp((int) (alphaBoxAmount * (data.getTime() + module.fadeTime.getValue() - System.currentTimeMillis())), 0, (int) maxBoxAlpha);
                final int fadeOutlineAlpha = MathHelper.clamp((int) (alphaOutlineAmount * (data.getTime() + module.fadeTime.getValue() - System.currentTimeMillis())), 0, (int) maxOutlineAlpha);

                Color box = new Color(boxColor.getRed(), boxColor.getGreen(), boxColor.getBlue(), fadeBoxAlpha);
                Color out = new Color(outlineColor.getRed(), outlineColor.getGreen(), outlineColor.getBlue(), fadeOutlineAlpha);

                matrices.scale(-1.0F, -1.0F, 1.0F);
                double widthX = player.getBoundingBox().maxX - player.getBoundingBox().minX + 1;
                double widthZ = player.getBoundingBox().maxZ - player.getBoundingBox().minZ + 1;

                matrices.scale((float) widthX, player.getHeight(), (float) widthZ);

                matrices.translate(0.0F, -1.501F, 0.0F);

                RenderUtil.color(box);
                model.render(0.0625f);
                RenderUtil.color(out);
                model.render(0.0625f);
            } finally {
                matrices.pop();
                RenderUtil.endRender();
            }
        }

        module.getPopDataList().removeIf(e -> e.getTime() + module.fadeTime.getValue() < System.currentTimeMillis());
    }

}
