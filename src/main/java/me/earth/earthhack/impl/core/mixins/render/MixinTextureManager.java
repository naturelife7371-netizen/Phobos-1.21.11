package me.earth.earthhack.impl.core.mixins.render;

import me.earth.earthhack.impl.core.ducks.render.ITextureManager;
import me.earth.earthhack.impl.util.render.image.EfficientTexture;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.HashMap;
import java.util.Map;

/**
 * 1.21.11 port of the dynamic texture counter.
 *
 * <p>TextureManager.mapTextureCounters and loadTexture were removed. The
 * counter is now kept locally and the texture is registered through
 * registerTexture(Identifier, AbstractTexture).</p>
 */
@Mixin(TextureManager.class)
public abstract class MixinTextureManager implements ITextureManager
{
    @Unique
    private final Map<String, Integer> textureCounters = new HashMap<>();

    @Shadow
    public abstract void registerTexture(Identifier id, AbstractTexture texture);

    @Override
    public Identifier getEfficientTextureIdentifier(String name,
                                                    EfficientTexture texture)
    {
        Integer counter = textureCounters.get(name);
        int next = counter == null ? 1 : counter + 1;
        textureCounters.put(name, next);
        Identifier id = Identifier.of("dynamic", String.format("%s_%d", name, next));
        registerTexture(id, texture);
        return id;
    }
}
