package me.earth.earthhack.impl.modules.player.spectate;

import me.earth.earthhack.impl.event.events.misc.UpdateEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.MovementInput;
import me.earth.earthhack.impl.util.minecraft.MovementUtil;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

final class ListenerUpdate extends ModuleListener<Spectate, UpdateEvent>
{
    public ListenerUpdate(Spectate module)
    {
        super(module, UpdateEvent.class);
    }

    @Override
    public void invoke(UpdateEvent event)
    {
        // baritone could set this to its PlayerMovementInput
        if (mc.player.input instanceof net.minecraft.client.input.KeyboardInput)
        {
            mc.player.input = new net.minecraft.client.input.Input();
        }

        EntityPlayerNoInterp render = module.render;
        EntityPlayerNoInterp fake   = module.fakePlayer;

        fake.refreshPositionAndAngles(
            mc.player.getX(),
            mc.player.getY(),
            mc.player.getZ(),
            mc.player.getYaw(),
            mc.player.getPitch());

        fake.setAbsorptionAmount(mc.player.getAbsorptionAmount());
        fake.setHealth(mc.player.getHealth());
        fake.hurtTime      = mc.player.hurtTime;
        fake.maxHurtTime   = mc.player.maxHurtTime;

        render.noClip = true;
        render.setAbsorptionAmount(mc.player.getAbsorptionAmount());
        render.setHealth(mc.player.getHealth());
        render.setAir(mc.player.getAir());
        render.getHungerManager().setFoodLevel(
                mc.player.getHungerManager().getFoodLevel());
        render.getHungerManager().setSaturationLevel(
                mc.player.getHungerManager().getSaturationLevel());
        render.setVelocity(0, 0, 0);
        render.preferredHand = mc.player.preferredHand;
        render.hurtTime      = mc.player.hurtTime;
        render.maxHurtTime   = mc.player.maxHurtTime;

        render.setYaw(render.getYaw() % 360.0f);
        render.setPitch(render.getPitch() % 360.0f);

        render.lastYaw = render.getYaw();
        render.lastPitch = render.getPitch();
        render.lastHeadYaw = render.getHeadYaw();

        while (render.getYaw() - render.lastYaw < -180.0f)
        {
            render.lastYaw -= 360.0f;
        }

        while (render.getYaw() - render.lastYaw >= 180.0f)
        {
            render.lastYaw += 360.0f;
        }

        while (render.getPitch() - render.lastPitch < -180.0f)
        {
            render.lastPitch -= 360.0f;
        }

        while (render.getPitch() - render.lastPitch >= 180.0f)
        {
            render.lastPitch += 360.0f;
        }

        while (render.getHeadYaw() - render.lastHeadYaw < -180.0F)
        {
            render.lastHeadYaw -= 360.0F;
        }

        while (render.getHeadYaw() - render.lastHeadYaw >= 180.0F)
        {
            render.lastHeadYaw += 360.0F;
        }

        render.lastX = render.getX();
        render.lastY = render.getY();
        render.lastZ = render.getZ();

        render.lastRenderX = render.getX();
        render.lastRenderY = render.getY();
        render.lastRenderZ = render.getZ();

        module.input.tick();
        Vec2f movement = module.input.getMovementInput();
        PlayerInput playerInput = module.input.playerInput;

        MovementInput moveInput = new MovementInput();
        moveInput.moveForward = movement.y;
        moveInput.moveStrafe = movement.x;
        moveInput.forwardKeyDown = playerInput.forward();
        moveInput.backKeyDown = playerInput.backward();
        moveInput.leftKeyDown = playerInput.left();
        moveInput.rightKeyDown = playerInput.right();
        moveInput.jump = playerInput.jump();
        moveInput.sneak = playerInput.sneak();
        moveInput.sprint = playerInput.sprint();

        double[] dir = MovementUtil.strafe(render, moveInput, 0.5f);
        if (movement.x != 0 || movement.y != 0)
        {
            render.setVelocity(dir[0], render.getVelocity().y, dir[1]);
        }
        else
        {
            render.setVelocity(0, render.getVelocity().y, 0);
        }

        if (playerInput.jump())
        {
            render.setVelocity(render.getVelocity().x,
                render.getVelocity().y + 0.5, render.getVelocity().z);
        }

        if (playerInput.sneak())
        {
            render.setVelocity(render.getVelocity().x,
                render.getVelocity().y - 0.5, render.getVelocity().z);
        }

        render.setBoundingBox(
            render.getBoundingBox()
                  .offset(render.getVelocity().x,
                          render.getVelocity().y,
                          render.getVelocity().z));

        render.resetPositionToBoundingBox();
    }

}
