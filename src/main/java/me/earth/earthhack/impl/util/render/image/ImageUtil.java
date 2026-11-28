package me.earth.earthhack.impl.util.render.image;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.core.ducks.render.ITextureManager;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.awt.image.DataBufferShort;
import java.awt.image.DataBufferUShort;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

public class ImageUtil implements Globals
{
    private static final Map<BufferedImage, NativeImageBackedTexture> LOADED =
            new IdentityHashMap<>();
    private static volatile Identifier boundImage;

    public static BufferedImage createFlipped(BufferedImage image)
    {
        AffineTransform at = new AffineTransform();
        at.concatenate(AffineTransform.getScaleInstance(1, -1));
        at.concatenate(AffineTransform.getTranslateInstance(0, -image.getHeight()));
        return createTransformed(image, at);
    }

    public static BufferedImage createTransformed(BufferedImage image, AffineTransform at)
    {
        BufferedImage newImage = new BufferedImage(
                image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = newImage.createGraphics();
        g.transform(at);
        g.drawImage(image, 0, 0, null);
        g.dispose();
        return newImage;
    }

    public static BufferedImage bufferedImageFromFile(File file) throws IOException
    {
        Image image = ImageIO.read(file);
        BufferedImage bimage = new BufferedImage(
                image.getWidth(null), image.getHeight(null),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D bGr = bimage.createGraphics();
        bGr.drawImage(image, 0, 0, null);
        bGr.dispose();
        return bimage;
    }

    // hashes image and caches image with hash so that performance of gif rendering is improved vastly
    public static EfficientTexture cacheBufferedImage(BufferedImage image, String format, String name)
            throws NoSuchAlgorithmException, IOException
    {
        EfficientTexture texture = new EfficientTexture(image);
        ((ITextureManager) mc.getTextureManager()).getEfficientTextureIdentifier(name, texture);
        return texture;
    }

    // generates md5 hash to be used as name for image to improve performance when rendering gifs
    public static void bindImage(BufferedImage bufferedImage)
            throws IOException, NoSuchAlgorithmException
    {
        String format = getImageFormat(bufferedImage);
        if (format == null)
        {
            throw new IOException("Unknown image format");
        }
        bindImage(bufferedImage, format);
    }

    public static void bindImage(BufferedImage bufferedImage, String format)
            throws IOException, NoSuchAlgorithmException
    {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (format == null)
        {
            throw new IOException("Unknown image format");
        }
        ImageIO.write(bufferedImage, format, outputStream);
        byte[] data = outputStream.toByteArray();
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(data);
        String name = hashName(md.digest());
        bindDynamicImage(bufferedImage, name);
    }

    /**
     * DynamicTexture and TextureManager#bindTexture were removed. The texture
     * is registered with the texture manager and the resulting identifier is
     * remembered so DrawContext based callers can draw it without GL state.
     */
    private static void bindDynamicImage(BufferedImage image, String name)
            throws NoSuchAlgorithmException, IOException
    {
        EfficientTexture texture = cacheBufferedImage(image, getImageFormat(image), name);
        boundImage = ((ITextureManager) mc.getTextureManager())
                .getEfficientTextureIdentifier(name, texture);
    }

    public static Identifier getBoundImage()
    {
        return boundImage;
    }

    private static String hashName(byte[] hash)
    {
        StringBuilder builder = new StringBuilder(hash.length * 2);
        for (byte value : hash)
        {
            builder.append(String.format("%02x", value));
        }
        return builder.toString();
    }

    public static String getImageFormat(BufferedImage image) throws IOException
    {
        ImageInputStream stream = ImageIO.createImageInputStream(image);
        Iterator<ImageReader> iter = ImageIO.getImageReaders(stream);
        if (!iter.hasNext())
        {
            return null;
        }
        ImageReader reader = iter.next();
        ImageReadParam param = reader.getDefaultReadParam();
        reader.setInput(stream, true, true);
        try
        {
            reader.read(0, param);
            return reader.getFormatName();
        }
        finally
        {
            reader.dispose();
            stream.close();
        }
    }

    /**
     * Uploads the image with {@link NativeImageBackedTexture} and returns the
     * GL name of the backing texture. The texture is retained for as long as
     * the returned id is in use, since the id itself owns no Java reference.
     */
    public static int loadImage(BufferedImage image) throws IOException, URISyntaxException
    {
        NativeImage nativeImage = new NativeImage(image.getWidth(), image.getHeight(), false);
        for (int y = 0; y < image.getHeight(); y++)
        {
            for (int x = 0; x < image.getWidth(); x++)
            {
                nativeImage.setColorArgb(x, y, image.getRGB(x, y));
            }
        }
        NativeImageBackedTexture texture =
                new NativeImageBackedTexture(() -> "earthhack-image", nativeImage);
        LOADED.put(image, texture);
        return texture.getGlTexture() instanceof GlTexture glTexture
                ? glTexture.getGlId() : -1;
    }

    public static ByteBuffer bufferedImageToByteBuffer(BufferedImage image)
    {
        ByteBuffer byteBuffer;
        DataBuffer dataBuffer = image.getRaster().getDataBuffer();

        if (dataBuffer instanceof DataBufferByte byteData)
        {
            byteBuffer = ByteBuffer.wrap(byteData.getData());
        }
        else if (dataBuffer instanceof DataBufferUShort ushortData)
        {
            byteBuffer = ByteBuffer.allocate(ushortData.getData().length * 2);
            byteBuffer.asShortBuffer().put(ShortBuffer.wrap(ushortData.getData()));
        }
        else if (dataBuffer instanceof DataBufferShort shortData)
        {
            byteBuffer = ByteBuffer.allocate(shortData.getData().length * 2);
            byteBuffer.asShortBuffer().put(ShortBuffer.wrap(shortData.getData()));
        }
        else if (dataBuffer instanceof DataBufferInt intData)
        {
            byteBuffer = ByteBuffer.allocate(intData.getData().length * 4);
            byteBuffer.asIntBuffer().put(IntBuffer.wrap(intData.getData()));
        }
        else
        {
            throw new IllegalArgumentException("Not implemented for data buffer type: "
                    + dataBuffer.getClass());
        }
        return byteBuffer;
    }
}
