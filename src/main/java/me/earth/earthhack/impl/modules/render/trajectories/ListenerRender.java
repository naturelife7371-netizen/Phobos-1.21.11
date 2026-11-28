package me.earth.earthhack.impl.modules.render.trajectories;

import me.earth.earthhack.impl.event.events.render.Render3DEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;

final class ListenerRender extends ModuleListener<Trajectories, Render3DEvent> {

    public ListenerRender(Trajectories module) {
        super(module, Render3DEvent.class);
    }

    @Override
    public void invoke(Render3DEvent event) {
        if (mc.player == null || mc.world == null
                || !mc.options.getPerspective().isFirstPerson())
            return;
        ItemStack mainHand = mc.player.getMainHandStack();
        ItemStack offHand = mc.player.getOffHandStack();
        if (!((!mainHand.isEmpty() && mainHand.getItem() instanceof BowItem)
                || (!mainHand.isEmpty() && module.isThrowable(mainHand.getItem()))
                || (!offHand.isEmpty() && module.isThrowable(offHand.getItem()))))
            return;

        RenderAdapter.bind(event);
        final double renderPosX = Interpolation.getRenderPosX();
        final double renderPosY = Interpolation.getRenderPosY();
        final double renderPosZ = Interpolation.getRenderPosZ();
        Item item = null;
        if (!mainHand.isEmpty()
                && (mainHand.getItem() instanceof BowItem
                    || module.isThrowable(mainHand.getItem()))) {
            item = mainHand.getItem();
        } else if (!offHand.isEmpty() && module.isThrowable(offHand.getItem())) {
            item = offHand.getItem();
        }
        if (item == null) return;

        MatrixStack matrices = event.matrices();
        VertexConsumer consumer = RenderAdapter.lines(1.0F, true);
        MatrixStack.Entry entry = matrices.peek();

        double posX = renderPosX - Math.cos(Math.toRadians(mc.player.getYaw())) * 0.16F;
        double posY = renderPosY + mc.player.getEyeHeight(mc.player.getPose()) - 0.1000000014901161;
        double posZ = renderPosZ - Math.sin(Math.toRadians(mc.player.getYaw())) * 0.16F;
        final float maxDist = module.getDistance(item);
        double motionX = -Math.sin(Math.toRadians(mc.player.getYaw()))
                * Math.cos(Math.toRadians(mc.player.getPitch())) * maxDist;
        double motionY = -Math.sin(Math.toRadians(
                mc.player.getPitch() - module.getThrowPitch(item))) * maxDist;
        double motionZ = Math.cos(Math.toRadians(mc.player.getYaw()))
                * Math.cos(Math.toRadians(mc.player.getPitch())) * maxDist;
        float power = BowItem.getPullProgress(mc.player.getItemUseTime());
        if (power > 1.0F) {
            power = 1.0F;
        }
        final float distance = (float) Math.sqrt(motionX * motionX
                + motionY * motionY + motionZ * motionZ);
        motionX /= distance;
        motionY /= distance;
        motionZ /= distance;

        final float pow = (item instanceof BowItem ? (power * 2.0F) : 1.0F)
                * module.getThrowVelocity(item);
        motionX *= pow;
        motionY *= pow;
        motionZ *= pow;
        if (!mc.player.isOnGround())
            motionY += mc.player.getVelocity().y;

        int color = module.color.getValue().getRGB();
        final float size = item instanceof BowItem ? 0.3F : 0.25F;
        boolean hasLanded = false;
        Entity landingOnEntity = null;
        HitResult landingPosition = null;
        double previousX = posX - renderPosX;
        double previousY = posY - renderPosY;
        double previousZ = posZ - renderPosZ;

        while (!hasLanded && posY > 0.0) {
            Vec3d present = new Vec3d(posX, posY, posZ);
            Vec3d future = new Vec3d(posX + motionX, posY + motionY, posZ + motionZ);
            BlockHitResult possibleLandingStrip = mc.world.raycast(new RaycastContext(
                    present, future, RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE, mc.player));
            if (possibleLandingStrip != null
                    && possibleLandingStrip.getType() != HitResult.Type.MISS) {
                landingPosition = possibleLandingStrip;
                hasLanded = true;
            }

            Box arrowBox = new Box(posX - size, posY - size, posZ - size,
                    posX + size, posY + size, posZ + size);
            List<Entity> entities = module.getEntitiesWithinAABB(
                    arrowBox.offset(motionX, motionY, motionZ).expand(1.0, 1.0, 1.0));
            for (Entity entity : entities) {
                if (!entity.canBeHitByProjectile() || entity == mc.player) {
                    continue;
                }
                Box hitBox = entity.getBoundingBox().expand(0.3F);
                var intercept = hitBox.raycast(present, future);
                if (intercept.isEmpty()) {
                    continue;
                }
                hasLanded = true;
                landingOnEntity = entity;
                landingPosition = new EntityHitResult(entity, intercept.get());
            }

            if (landingOnEntity != null) {
                color = 0xFFFF0000;
            }

            posX += motionX;
            posY += motionY;
            posZ += motionZ;
            final float motionAdjustment = 0.99F;
            motionX *= motionAdjustment;
            motionY *= motionAdjustment;
            motionZ *= motionAdjustment;
            motionY -= module.getGravity(item);

            double x = posX - renderPosX;
            double y = posY - renderPosY;
            double z = posZ - renderPosZ;
            RenderAdapter.line(consumer, entry,
                    previousX, previousY, previousZ, x, y, z, color, 1.0F);
            previousX = x;
            previousY = y;
            previousZ = z;
        }

        if (module.landed.getValue()
                && landingPosition instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK) {
            if (landingOnEntity != null) {
                drawLandingCircle(consumer, matrices,
                        posX - renderPosX, posY - renderPosY, posZ - renderPosZ,
                        blockHit.getSide(), 0xFF000000, 2.5F);
                drawLandingCircle(consumer, matrices,
                        posX - renderPosX, posY - renderPosY, posZ - renderPosZ,
                        blockHit.getSide(), 0xFFFF0000, 0.1F);
            } else {
                drawLandingCircle(consumer, matrices,
                        posX - renderPosX, posY - renderPosY, posZ - renderPosZ,
                        blockHit.getSide(), module.color.getValue().getRGB(), 1.0F);
            }
        }
    }

    private void drawLandingCircle(VertexConsumer consumer, MatrixStack matrices,
                                   double x, double y, double z, Direction side,
                                   int color, float width)
    {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(new Quaternionf().rotationTo(
                new Vector3f(0.0F, 1.0F, 0.0F), side.getUnitVector()));
        MatrixStack.Entry entry = matrices.peek();
        drawCircle(consumer, entry, -0.15F, color, width);
        drawCircle(consumer, entry, 0.15F, color, width);
        for (int i = 0; i < 8; i++)
        {
            double a = i * Math.PI / 4.0;
            double b = (i + 1) * Math.PI / 4.0;
            RenderAdapter.line(consumer, entry,
                    Math.cos(a) * 0.5, -0.15, Math.sin(a) * 0.5,
                    Math.cos(a) * 0.5, 0.15, Math.sin(a) * 0.5,
                    color, width);
            RenderAdapter.line(consumer, entry,
                    Math.cos(a) * 0.5, 0.15, Math.sin(a) * 0.5,
                    Math.cos(b) * 0.5, 0.15, Math.sin(b) * 0.5,
                    color, width);
        }
        matrices.pop();
    }

    private void drawCircle(VertexConsumer consumer, MatrixStack.Entry entry,
                            double height, int color, float width)
    {
        for (int i = 0; i < 8; i++)
        {
            double a = i * Math.PI / 4.0;
            double b = (i + 1) * Math.PI / 4.0;
            RenderAdapter.line(consumer, entry,
                    Math.cos(a) * 0.5, height, Math.sin(a) * 0.5,
                    Math.cos(b) * 0.5, height, Math.sin(b) * 0.5,
                    color, width);
        }
    }
}
