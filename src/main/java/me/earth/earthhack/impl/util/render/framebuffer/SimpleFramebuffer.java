package me.earth.earthhack.impl.util.render.framebuffer;

/**
 * Framebuffer with nothing but a color texture attachment.
 *
 * The manual GL allocation is replaced by the vanilla SimpleFramebuffer, which
 * owns the color attachment for the current backend.
 *
 * @author megyn
 */
public class SimpleFramebuffer extends Framebuffer
{
	public SimpleFramebuffer(int width, int height)
	{
		super(width, height);
	}

	@Override
	protected void setupFramebuffer(int width, int height)
	{
		buffer = new net.minecraft.client.gl.SimpleFramebuffer(
				"earthhack-simple-framebuffer", width, height, false);
		checkSetupFramebuffer();
	}

	public int getFramebufferTexture()
	{
		return textureId(buffer.getColorAttachment());
	}
}
