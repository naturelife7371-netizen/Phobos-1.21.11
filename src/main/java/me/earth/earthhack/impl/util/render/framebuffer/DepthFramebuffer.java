package me.earth.earthhack.impl.util.render.framebuffer;

/**
 * Framebuffer with a color texture and a depth texture.
 *
 * Allocation is delegated to {@link net.minecraft.client.gl.SimpleFramebuffer}
 * with the depth attachment enabled; the legacy texture ids are derived from
 * the backend textures when running on OpenGL.
 */
public class DepthFramebuffer extends Framebuffer
{
	public DepthFramebuffer(int width, int height)
	{
		super(width, height);
	}

	@Override
	protected void setupFramebuffer(int width, int height)
	{
		buffer = new net.minecraft.client.gl.SimpleFramebuffer(
				"earthhack-depth-framebuffer", width, height, true);
		checkSetupFramebuffer();
	}

	public int getFramebufferTexture()
	{
		return textureId(buffer.getColorAttachment());
	}

	public int getDepthTexture()
	{
		return textureId(buffer.getDepthAttachment());
	}
}
