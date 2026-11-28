package me.earth.earthhack.impl.modules.combat.aimbot;

import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.entity.EntityUtil;
import me.earth.earthhack.impl.util.minecraft.entity.module.EntityTypeModule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

// TODO: Best AimBot ever, use an ArrowEntity
//  to check if the arrow would hit any blocks
public class AimBot extends EntityTypeModule
{
    protected final Setting<Boolean> silent =
        register(new BooleanSetting("Silent", true));
    protected final Setting<Boolean> fov =
        register(new BooleanSetting("Fov", false));
    protected final Setting<Integer> extrapolate =
        register(new NumberSetting<>("Extrapolate", 0, 0, 10));
    protected final Setting<Double> maxRange =
        register(new NumberSetting<>("MaxRange", 100.0, 0.0, 500.0));

    protected Entity target;
    protected float yaw;
    protected float pitch;

    public AimBot()
    {
        super("AimBot", Category.Combat);
        this.listeners.add(new ListenerMotion(this));
        this.listeners.add(new ListenerGameLoop(this));
        this.unregister(this.vehicles);
        this.unregister(this.misc);
    }

    @Override
    public String getDisplayInfo()
    {
        return target != null ? target.getName().getString() : null;
    }

    public Entity getTarget()
    {
        Entity closest = null;
        double closestAngle  = 360.0;
        double x = RotationUtil.getRotationPlayer().getX();
        double y = RotationUtil.getRotationPlayer().getY();
        double z = RotationUtil.getRotationPlayer().getZ();
        float  h = mc.player.getEyeHeight(mc.player.getPose());
        for (Entity entity : java.util.stream.StreamSupport.stream(mc.world.getEntities().spliterator(), false).collect(java.util.stream.Collectors.toList()))
        {
            if (!(entity instanceof LivingEntity)
                || entity.equals(mc.player)
                || entity.equals(RotationUtil.getRotationPlayer())
                || !EntityUtil.isValid(entity, maxRange.getValue())
                || !this.isValid(entity)
                || (!RayTraceUtil.canBeSeen(
                        new Vec3d(entity.getX(),
                                  entity.getY() + entity.getEyeHeight(entity.getPose()),
                                  entity.getZ()),
                        x, y, z, h)
                    && !RayTraceUtil.canBeSeen(
                        new Vec3d(entity.getX(),
                                  entity.getY() + entity.getEyeHeight(entity.getPose()) / 2.0,
                                  entity.getZ()),
                        x, y, z, h)
                    && !RayTraceUtil.canBeSeen(
                        new Vec3d(entity.getX(), entity.getY(), entity.getZ()),
                        x, y, z, h)))
            {
                continue;
            }

            double angle = RotationUtil.getAngle(entity, 1.4);
            if (fov.getValue() && angle > mc.options.getFov().getValue() / 2)
            {
                continue;
            }

            if (angle < closestAngle
                && (!fov.getValue()
                    || angle < mc.options.getFov().getValue() / 2))
            {
                closest = entity;
                closestAngle = angle;
            }
        }

        return closest;
    }

}
