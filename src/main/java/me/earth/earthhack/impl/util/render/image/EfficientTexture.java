package me.earth.earthhack.impl.util.render.image;

import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.ResourceManager;

import java.awt.image.BufferedImage;
import java.io.IOException;

/**
 * Texture that does not store pixel data on the cpu.
 * Should be used when storing large amounts of textures is necessary.
 *
 * The removed GL texture allocation is replaced by a
 * {@link NativeImageBackedTexture}; the raw GL name is still exposed for the
 * few compatibility paths that need it.
 *
 * @author megyn
 */
public class EfficientTexture extends NativeImageBackedTexture
{
    private int[] textureData;
    /** width of this icon in pixels */
    private final int width;
    /** height of this icon in pixels */
    private final int height;

    public EfficientTexture(BufferedImage bufferedImage)
    {
        this(bufferedImage.getWidth(), bufferedImage.getHeight());
        int[] pixels = new int[width * height];
        bufferedImage.getRGB(0, 0, width, height, pixels, 0, width);
        this.textureData = pixels;
        this.updateEfficientTexture();
    }

    public EfficientTexture(int textureWidth, int textureHeight)
    {
        super("earthhack-efficient-texture", textureWidth, textureHeight, false);
        this.width = textureWidth;
        this.height = textureHeight;
        this.textureData = new int[textureWidth * textureHeight];
    }

    public int getGlTextureId()
    {
        return getGlTexture() instanceof GlTexture texture ? texture.getGlId() : -1;
    }

    /** Kept for the texture manager bridge; dynamic textures never load resources. */
    public void loadTexture(ResourceManager manager) throws IOException
    {
    }

    private void updateEfficientTexture()
    {
        NativeImage image = getImage();
        for (int y = 0; y < height; y++)
        {
            for (int x = 0; x < width; x++)
            {
                image.setColorArgb(x, y, textureData[y * width + x]);
            }
        }
        upload();
        textureData = new int[0];
    }
}
