package me.earth.earthhack.impl.core.mixins.render.entity;

import me.earth.earthhack.impl.core.ducks.render.entity.IEntityRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/* Invokers live apart from MixinEntityRenderer because that mixin also
 * injects into getFov/tiltViewWhenHurt; sharing the refmap key makes the
 * Mixin annotation processor report a mapping conflict. */
@Mixin(GameRenderer.class)
public abstract class MixinGameRendererInvoker implements IEntityRenderer
{
    @Override
    @Invoker("getFov")
    public abstract float invokeGetFov(Camera camera,
                                       float tickDelta,
                                       boolean useFovSetting);

    @Override
    @Invoker("tiltViewWhenHurt")
    public abstract void invokeTiltViewWhenHurt(MatrixStack matrices,
                                               float tickProgress);

    @Override
    @Invoker("setBlockOutlineEnabled")
    public abstract void invokeSetBlockOutlineEnabled(boolean enabled);
}
