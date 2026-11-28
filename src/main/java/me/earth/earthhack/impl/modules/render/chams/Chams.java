package me.earth.earthhack.impl.modules.render.chams;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.*;
import me.earth.earthhack.impl.event.events.render.ModelRenderEvent;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.render.ModelRenderBridge;
import me.earth.earthhack.impl.modules.render.chams.mode.ChamsMode;
import me.earth.earthhack.impl.modules.render.chams.mode.WireFrameMode;
import me.earth.earthhack.impl.util.minecraft.EntityType;
import me.earth.earthhack.impl.util.render.GlShader;
import me.earth.earthhack.impl.util.render.OutlineUtil;
import me.earth.earthhack.impl.util.render.RenderUtil;
import me.earth.earthhack.impl.util.render.TextureLoader;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import net.minecraft.client.texture.DynamicTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Chams extends Module
{
    public static final Identifier GALAXY_LOCATION =
            Identifier.of("earthhack:textures/client/galaxy.jpg");

    protected int texID = -1;

    public final Setting<ChamsMode> mode        =
            register(new EnumSetting<>("Mode", ChamsMode.Normal));
    protected final Setting<Boolean> self          =
            register(new BooleanSetting("Self", false));
    protected final Setting<Boolean> players       =
            register(new BooleanSetting("Players", true));
    protected final Setting<Boolean> animals       =
            register(new BooleanSetting("Animals", false));
    protected final Setting<Boolean> monsters      =
            register(new BooleanSetting("Monsters", false));
    protected final Setting<Boolean> texture       =
            register(new BooleanSetting("Texture", false));
    protected final Setting<Boolean> xqz           =
            register(new BooleanSetting("XQZ", true));
    protected final Setting<Boolean> armor         =
            register(new BooleanSetting("Armor", true));
    protected final Setting<Float> z             =
            new NumberSetting<>("Z", -2000.0f, -5000.0f, 5000.0f); // not registered until we need it later
    protected final Setting<Float> mixFactor      =
            register(new NumberSetting<>("MixFactor", 1.0f, 0.0f, 1.0f));
    protected final Setting<String> image      =
            register(new StringSetting("Image", "None!"));
    protected final Setting<Color> color           =
            register(new ColorSetting("Color", new Color(255, 255, 255, 255)));
    protected final Setting<Color> wallsColor      =
            register(new ColorSetting("WallsColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> friendColor     =
            register(new ColorSetting("FriendColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> friendWallColor =
            register(new ColorSetting("FriendWallsColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> enemyColor      =
            register(new ColorSetting("EnemyColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> enemyWallsColor =
            register(new ColorSetting("EnemyWallsColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> armorColor           =
            register(new ColorSetting("ArmorColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> armorFriendColor     =
            register(new ColorSetting("ArmorFriendColor", new Color(255, 255, 255, 255)));
    protected final Setting<Color> armorEnemyColor      =
            register(new ColorSetting("ArmorEnemyColor", new Color(255, 255, 255, 255)));

    public final Setting<WireFrameMode> wireframe    =
        register(new EnumSetting<>("Wireframe", WireFrameMode.None));
    public final Setting<Boolean> wireWalls    =
        register(new BooleanSetting("WireThroughWalls", false));
    public final NumberSetting<Float> lineWidth =
        register(new NumberSetting<>("LineWidth" , 1f , 0.1f , 4f));
    public final Setting<Color> wireFrameColor =
        register(new ColorSetting("WireframeColor", new Color(255, 255, 255, 255)));
    protected final Setting<String> customShaderLocation      =
        register(new StringSetting("CustomShaderLocation", "None!"));
    protected final Setting<Boolean> refreshCustomShader =
        register(new BooleanSetting("RefreshCustomShader", false));

    protected boolean force;
    protected boolean hasImageChammed;
    protected boolean renderLayers;
    protected boolean renderModels;
    protected final GlShader fireShader = GlShader.createShader("chams");
    protected final GlShader galaxyShader = GlShader.createShader("stars");
    protected final GlShader waterShader = GlShader.createShader("water");
    protected final GlShader alphaShader = GlShader.createShader("alpha");
    protected final GlShader imageShader = GlShader.createShader("image");
    protected GlShader customShader = GlShader.createShader("stars");
    protected final long initTime = System.currentTimeMillis();
    protected boolean gif = false;

    protected DynamicTexture dynamicTexture;

    public Chams()
    {
        super("Chams", Category.Render);
        this.listeners.add(new ListenerModelPre(this));
        this.listeners.add(new ListenerModelPost(this));
        this.listeners.add(new ListenerRender(this));
        this.listeners.add(new ListenerRenderEntity(this));
        this.listeners.add(new ListenerRenderLayers(this));
        this.setData(new ChamsData(this));
        // registerTexture only inserts a ResourceTexture; 1.8 lazily uploaded
        // it on first bind, so do the equivalent here before any RenderLayer
        // can dereference its GpuTextureView.
        TextureLoader.ensure(Chams.GALAXY_LOCATION);
        this.customShaderLocation.addObserver(e -> {
            if (!e.isCancelled() && !"None!".equalsIgnoreCase(e.getValue())) {
                loadCustomShader(e.getValue());
            }
        });
        this.refreshCustomShader.addObserver(e -> {
            if (e.getValue()) {
                e.setCancelled(true);
                loadCustomShader(customShaderLocation.getValue());
            }
        });
    }

    private void loadCustomShader(String location) {
        File file = new File(location);
        try (FileInputStream fis = new FileInputStream(file)) {
            GlShader shader = GlShader.createShader(file.getName(), fis);
            if (shader == null) {
                ChatUtil.sendMessage(TextColor.RED + "Could not load custom shader! Check the logs.");
            } else {
                ChatUtil.sendMessage(TextColor.GREEN + "Custom shader loaded successfully.");
                this.customShader = shader;
            }
        } catch (IOException ex) {
            ChatUtil.sendMessage(TextColor.RED + "Can not load custom shader: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    protected void doWireFrame(ModelRenderEvent event) {
        if (!isValid(event.getEntity())) {
            return;
        }

        Color wireColor = wireFrameColor.getValue();
        ModelRenderBridge.wireframe(event.getModel(), wireColor.getRGB(),
                lineWidth.getValue(), wireWalls.getValue());
    }

    public boolean isValid(Entity entity, ChamsMode modeIn)
    {
        return this.isEnabled() && modeIn == mode.getValue() && isValid(entity);
    }

    public boolean isValid(Entity entity)
    {
        Entity renderEntity = RenderUtil.getEntity();
        if (entity == null)
        {
            return false;
        }
        else if (!self.getValue() && entity.equals(renderEntity))
        {
            return false;
        }
        else if (players.getValue() && entity instanceof PlayerEntity)
        {
            return true;
        }
        else if (!monsters.getValue()
                    || !EntityType.isMonster(entity)
                && !EntityType.isBoss(entity))
        {
            return animals.getValue()
                    && (EntityType.isAngry(entity)
                        || EntityType.isAnimal(entity));
        }
        else
        {
            return true;
        }
    }

    protected Color getVisibleColor(Entity entity) {
        if (Managers.FRIENDS.contains(entity)) {
            return friendColor.getValue();
        } else if (Managers.ENEMIES.contains(entity)) {
            return enemyColor.getValue();
        } else {
            return color.getValue();
        }
    }

    protected Color getWallsColor(Entity entity) {
        if (Managers.FRIENDS.contains(entity)) {
            return friendWallColor.getValue();
        } else if (Managers.ENEMIES.contains(entity)) {
            return enemyWallsColor.getValue();
        } else {
            return wallsColor.getValue();
        }
    }

    public Color getArmorVisibleColor(Entity entity) {
        if (Managers.FRIENDS.contains(entity)) {
            return armorFriendColor.getValue();
        } else if (Managers.ENEMIES.contains(entity)) {
            return armorEnemyColor.getValue();
        } else {
            return armorColor.getValue();
        }
    }

    protected void checkSetupFBO() {
        OutlineUtil.checkSetupFBO();
    }

    public boolean shouldArmorChams() {
        return armor.getValue();
    }

    public boolean isImageChams() {
        return mode.getValue() == ChamsMode.Image;
    }

    public float getAlpha() {
        return color.getValue().getAlpha() / 255.0f;
    }
}
