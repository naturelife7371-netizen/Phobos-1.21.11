package me.earth.earthhack.impl.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;

import java.io.IOException;

/**
 * 1.21.11 only uploads a {@link ReloadableTexture} during a resource reload.
 * {@link TextureManager#registerTexture(Identifier)} merely puts a fresh
 * {@code ResourceTexture} into the map, leaving its GpuTextureView null. Any
 * RenderLayer that resolves such an identifier crashes in
 * RenderSetup.getTextures() with "Texture view does not exist".
 *
 * <p>1.8 bound textures lazily, so archived module code never had to do this.
 * This helper restores that behaviour for identifiers created by the port.</p>
 */
public final class TextureLoader
{
    private TextureLoader() { }

    /** Ensures the identifier has an uploaded GPU view before it is drawn. */
    public static void ensure(Identifier id)
    {
        if (id == null)
        {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getTextureManager() == null)
        {
            return;
        }
        TextureManager manager = client.getTextureManager();
        AbstractTexture texture = manager.getTexture(id);
        if (!(texture instanceof ReloadableTexture reloadable))
        {
            // NativeImageBackedTexture and DynamicTexture upload themselves.
            return;
        }
        try
        {
            texture.getGlTextureView();
            return;
        }
        catch (IllegalStateException ignored)
        {
            // Registered after the last reload: upload it now, like 1.8 did.
        }
        try (TextureContents contents =
                     reloadable.loadContents(client.getResourceManager()))
        {
            reloadable.reload(contents);
        }
        catch (IOException | RuntimeException exception)
        {
            // A real view is still required; the missing texture has one and
            // keeps the game alive instead of throwing on every frame.
            reloadable.reload(TextureContents.createMissing());
        }
    }
}
