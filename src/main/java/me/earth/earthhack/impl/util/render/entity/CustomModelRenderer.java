package me.earth.earthhack.impl.util.render.entity;

import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders a group of CubeRenderers.
 *
 * The legacy GlStateManager stack matrix operations are mapped to the current
 * {@link MatrixStack} supplied by the render event.
 *
 * @author megyn
 */
public class CustomModelRenderer
{
    public float rotationPointX;
    public float rotationPointY;
    public float rotationPointZ;
    public float rotateAngleX;
    public float rotateAngleY;
    public float rotateAngleZ;
    public float offsetX;
    public float offsetY;
    public float offsetZ;

    public boolean isHidden;
    public boolean showModel = true;

    private List<BoxRenderer> renderers = new ArrayList<>();
    private List<CustomModelRenderer> children = new ArrayList<>();

    private static MatrixStack matrices()
    {
        return RenderAdapter.matrices();
    }

    private static void translate(double x, double y, double z)
    {
        matrices().translate(x, y, z);
    }

    private static void rotate(float angle, float x, float y, float z)
    {
        matrices().multiply(new Quaternionf().rotateAxis(
                (float) Math.toRadians(angle), x, y, z));
    }

    public void renderWithScale(float scale)
    {
        if (!this.isHidden)
        {
            if (this.showModel)
            {
                translate(this.offsetX, this.offsetY, this.offsetZ);

                if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F)
                {
                    if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F)
                    {
                        doRender(scale);
                        for (CustomModelRenderer child : children)
                        {
                            child.renderWithScale(scale);
                        }
                    }
                    else
                    {
                        translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
                        doRender(scale);

                        for (CustomModelRenderer child : children)
                        {
                            child.renderWithScale(scale);
                        }

                        translate(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
                    }
                }
                else
                {
                    matrices().push();
                    translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);

                    if (this.rotateAngleZ != 0.0F)
                    {
                        rotate(this.rotateAngleZ * (180F / (float) Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.rotateAngleY != 0.0F)
                    {
                        rotate(this.rotateAngleY * (180F / (float) Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.rotateAngleX != 0.0F)
                    {
                        rotate(this.rotateAngleX * (180F / (float) Math.PI), 1.0F, 0.0F, 0.0F);
                    }

                    doRender(scale);

                    for (CustomModelRenderer child : children)
                    {
                        child.renderWithScale(scale);
                    }

                    matrices().pop();
                }

                translate(-this.offsetX, -this.offsetY, -this.offsetZ);
            }
        }
    }

    public void renderWithRotation(float scale)
    {
        if (!this.isHidden)
        {
            if (this.showModel)
            {
                matrices().push();
                translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);

                if (this.rotateAngleY != 0.0F)
                {
                    rotate(this.rotateAngleY * (180F / (float) Math.PI), 0.0F, 1.0F, 0.0F);
                }

                if (this.rotateAngleX != 0.0F)
                {
                    rotate(this.rotateAngleX * (180F / (float) Math.PI), 1.0F, 0.0F, 0.0F);
                }

                if (this.rotateAngleZ != 0.0F)
                {
                    rotate(this.rotateAngleZ * (180F / (float) Math.PI), 0.0F, 0.0F, 1.0F);
                }

                doRender(scale);
                matrices().pop();
            }
        }
    }

    /**
     * Allows the changing of Angles after a box has been rendered
     */
    public void postRender(float scale)
    {
        if (!this.isHidden)
        {
            if (this.showModel)
            {
                if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F)
                {
                    if (this.rotationPointX != 0.0F || this.rotationPointY != 0.0F || this.rotationPointZ != 0.0F)
                    {
                        translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
                    }
                }
                else
                {
                    translate(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);

                    if (this.rotateAngleZ != 0.0F)
                    {
                        rotate(this.rotateAngleZ * (180F / (float) Math.PI), 0.0F, 0.0F, 1.0F);
                    }

                    if (this.rotateAngleY != 0.0F)
                    {
                        rotate(this.rotateAngleY * (180F / (float) Math.PI), 0.0F, 1.0F, 0.0F);
                    }

                    if (this.rotateAngleX != 0.0F)
                    {
                        rotate(this.rotateAngleX * (180F / (float) Math.PI), 1.0F, 0.0F, 0.0F);
                    }
                }
            }
        }
    }

    public void doRender(float scale)
    {
        for (BoxRenderer renderer : renderers)
        {
            renderer.render(scale);
        }
    }

    public void addBox(float offX, float offY, float offZ,
                       float width, float height, float depth, float delta)
    {

    }

}
