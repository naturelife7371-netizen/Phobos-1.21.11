package me.earth.earthhack.impl.modules.render.esp;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Complexity;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.ColorSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.modules.render.esp.mode.EspMode;
import me.earth.earthhack.impl.util.minecraft.EntityType;
import me.earth.earthhack.impl.util.minecraft.PushMode;
import me.earth.earthhack.impl.util.render.Interpolation;
import me.earth.earthhack.impl.util.render.OutlineUtil;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import me.earth.earthhack.impl.util.render.RenderUtil;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.TrappedChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

import java.awt.Color;
import java.util.ArrayList;

//TODO: Cleanup!
public class ESP extends Module {
    // Reused every frame instead of allocating a new Color for every entity
    // and storage block. java.awt.Color is immutable, so this is safe.
    private static final Color STORAGE_TRAPPED_INSIDE = new Color(250, 54, 0, 60);
    private static final Color STORAGE_CHEST_INSIDE = new Color(234, 183, 88, 60);
    private static final Color STORAGE_ENDER_INSIDE = new Color(174, 0, 255, 60);
    private static final Color STORAGE_SHULKER_INSIDE = new Color(81, 140, 255, 60);
    private static final Color STORAGE_TRAPPED_OUTLINE = new Color(250, 54, 0, 255);
    private static final Color STORAGE_CHEST_OUTLINE = new Color(234, 183, 88, 255);
    private static final Color STORAGE_ENDER_OUTLINE = new Color(174, 0, 255, 255);
    private static final Color ITEM_COLOR = new Color(255, 255, 255, 255);
    private static final Color VEHICLE_COLOR = new Color(200, 100, 0, 255);
    private static final Color ANIMAL_COLOR = new Color(0, 200, 0, 255);
    private static final Color MONSTER_COLOR = new Color(200, 60, 60, 255);
    private static final Color CRYSTAL_COLOR = new Color(200, 100, 200, 255);

    public static boolean isRendering;
    public final Setting<EspMode> mode =
            register(new EnumSetting<>("Mode", EspMode.Outline));
    protected final Setting<Boolean> players =
            register(new BooleanSetting("Players", true));
    protected final Setting<Boolean> monsters =
            register(new BooleanSetting("Monsters", false));
    protected final Setting<Boolean> animals =
            register(new BooleanSetting("Animals", false));
    protected final Setting<Boolean> vehicles =
            register(new BooleanSetting("Vehicles", false));
    protected final Setting<Boolean> misc =
            register(new BooleanSetting("Other", false));
    protected final Setting<Boolean> items =
            register(new BooleanSetting("Items", false));
    protected final Setting<Boolean> storage =
            register(new BooleanSetting("Storage", false));
    protected final Setting<Float> storageRange =
            register(new NumberSetting<>("Storage-Range", 1000.0f, 0.0f, 1000.0f));
    protected final Setting<Float> lineWidth =
            register(new NumberSetting<>("LineWidth", 3.0f, 0.1f, 10.0f));
    protected final Setting<Boolean> hurt =
            register(new BooleanSetting("Hurt", false));
    protected final Setting<Boolean> phase =
            register(new BooleanSetting("Phase", false))
                    .setComplexity(Complexity.Expert);
    protected final Setting<PushMode> pushMode =
            register(new EnumSetting<>("PhasePushDetect", PushMode.None))
                    .setComplexity(Complexity.Expert);
    public final Setting<Color> color =
            register(new ColorSetting("Color", new Color(255, 255, 255, 255)));
    public final Setting<Color> invisibleColor =
            register(new ColorSetting("InvisibleColor", new Color(180, 180, 255, 255)));
    public final Setting<Color> friendColor =
            register(new ColorSetting("FriendColor", new Color(50, 255, 50, 255)));
    public final Setting<Color> targetColor =
            register(new ColorSetting("TargetColor", new Color(255, 0, 0, 255)));
    protected final Setting<Float> scale =
            register(new NumberSetting<>("Scale", 0.003f, 0.001f, 0.01f));

    protected final ArrayList<PlayerEntity> phasing = new ArrayList<>();

    public ESP() {
        super("ESP", Category.Render);
        this.listeners.add(new ListenerRender(this));
        this.listeners.add(new ListenerModel(this));
        this.listeners.add(new ListenerRenderCrystal(this));
        this.listeners.add(new ListenerTick(this));
        this.setData(new ESPData(this));
    }

    @Override
    protected void onDisable() {
        isRendering = false;
        phasing.clear();
    }

    protected boolean isValid(Entity entity) {
        Entity renderEntity = RenderUtil.getEntity();
        return entity != null
                && !entity.isRemoved()
                && !entity.equals(renderEntity)
                && (EntityType.isAnimal(entity) && animals.getValue()
                || EntityType.isMonster(entity) && monsters.getValue()
                || entity instanceof EndCrystalEntity && misc.getValue()
                || entity instanceof PlayerEntity && players.getValue()
                || EntityType.isVehicle(entity) && vehicles.getValue());
    }

    protected void drawTileEntities(Frustum frustum) {
        if (mc.world == null || mc.player == null) {
            return;
        }

        try {
            double range = storageRange.getValue();
            double rangeSquared = range * range;
            for (BlockEntity tileEntity : mc.world.getBlockEntities()) {
                if (!(tileEntity instanceof ChestBlockEntity
                        || tileEntity instanceof EnderChestBlockEntity
                        || tileEntity instanceof ShulkerBoxBlockEntity)) {
                    continue;
                }

                BlockPos pos = tileEntity.getPos();
                if (mc.player.squaredDistanceTo(
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                        > rangeSquared) {
                    continue;
                }

                Box visible = storageWorldBox(pos);
                if (tileEntity instanceof ChestBlockEntity) {
                    BlockPos adjacent = adjacentChest(tileEntity);
                    if (adjacent != null) {
                        visible = visible.union(storageWorldBox(adjacent));
                    }
                }

                // Off-screen storages contribute nothing and used to be sent
                // through the line consumer every frame. The frustum works in
                // world space, so never feed it a camera-relative box.
                if (frustum != null && !frustum.isVisible(visible)) {
                    continue;
                }

                Box bb = visible.offset(-Interpolation.getRenderPosX(),
                                        -Interpolation.getRenderPosY(),
                                        -Interpolation.getRenderPosZ());
                RenderUtil.drawBox(bb, insideColor(tileEntity));
                RenderUtil.drawOutline(bb, lineWidth.getValue(),
                        outlineColor(tileEntity));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Box storageWorldBox(BlockPos pos) {
        return new Box(pos.getX() + 0.0625, pos.getY(), pos.getZ() + 0.0625,
                pos.getX() + 0.94, pos.getY() + 0.875, pos.getZ() + 0.94);
    }

    private BlockPos adjacentChest(BlockEntity tileEntity) {
        BlockState state = tileEntity.getCachedState();
        ChestType type = state.get(ChestBlock.CHEST_TYPE);
        if (type == ChestType.SINGLE) {
            return null;
        }

        Direction facing = state.get(ChestBlock.FACING);
        Direction direction = type == ChestType.LEFT
                ? facing.rotateYClockwise()
                : facing.rotateYCounterclockwise();
        BlockPos adjacent = tileEntity.getPos().offset(direction);
        BlockEntity other = tileEntity.getWorld() == null
                ? null : tileEntity.getWorld().getBlockEntity(adjacent);
        return other instanceof ChestBlockEntity ? adjacent : null;
    }

    protected Color insideColor(BlockEntity tileEntity) {
        if (tileEntity instanceof TrappedChestBlockEntity) {
            return STORAGE_TRAPPED_INSIDE;
        }
        if (tileEntity instanceof ChestBlockEntity) {
            return STORAGE_CHEST_INSIDE;
        }
        if (tileEntity instanceof EnderChestBlockEntity) {
            return STORAGE_ENDER_INSIDE;
        }
        if (tileEntity instanceof ShulkerBoxBlockEntity) {
            return STORAGE_SHULKER_INSIDE;
        }
        return color.getValue();
    }

    protected Color outlineColor(BlockEntity tileEntity) {
        if (tileEntity instanceof TrappedChestBlockEntity) {
            return STORAGE_TRAPPED_OUTLINE;
        }
        if (tileEntity instanceof ChestBlockEntity) {
            return STORAGE_CHEST_OUTLINE;
        }
        if (tileEntity instanceof EnderChestBlockEntity) {
            return STORAGE_ENDER_OUTLINE;
        }
        return color.getValue();
    }

    protected void colorTileEntityInside(BlockEntity tileEntity) {
        RenderUtil.color(insideColor(tileEntity));
    }

    protected void colorTileEntity(BlockEntity tileEntity) {
        RenderUtil.color(outlineColor(tileEntity));
    }

    protected Color getEntityColor(Entity entity) {
        Entity target = Managers.TARGET.getKillAura();
        Entity target1 = Managers.TARGET.getCrystal();
        PlayerEntity target2 = Managers.TARGET.getAutoCrystal();
        if (entity.equals(target) || entity.equals(target1) || entity.equals(target2)) {
            return targetColor.getValue();
        }
        if (entity instanceof ItemEntity) {
            return ITEM_COLOR;
        } else if (EntityType.isVehicle(entity) && vehicles.getValue()) {
            return VEHICLE_COLOR;
        } else if (EntityType.isAnimal(entity)
                && animals.getValue()) {
            return ANIMAL_COLOR;
        } else if (EntityType.isMonster(entity)
                || EntityType.isAngry(entity)
                && monsters.getValue()) {
            return MONSTER_COLOR;
        } else if (entity instanceof EndCrystalEntity && misc.getValue()) {
            return CRYSTAL_COLOR;
        } else if (entity instanceof PlayerEntity && players.getValue()) {
            PlayerEntity player = (PlayerEntity) entity;
            if (player.isInvisible()) {
                return invisibleColor.getValue();
            }
            if (Managers.FRIENDS.contains(player)) {
                return friendColor.getValue();
            }
            return color.getValue();
        } else {
            return color.getValue();
        }
    }

    protected void checkSetupFBO() {
        OutlineUtil.checkSetupFBO();
    }

    protected void setupFBO(Object framebuffer) {
        OutlineUtil.setupFBO(framebuffer);
    }

    public void renderOne(float lineWidth) {
        OutlineUtil.renderOne();
        RenderAdapter.lineWidth(lineWidth);
        checkSetupFBO();
    }

    public void renderTwo() {
        OutlineUtil.renderTwo();
    }

    public void renderThree() {
        OutlineUtil.renderThree();
    }

    public void renderFour(Color color) {
        RenderUtil.color(color);
        OutlineUtil.renderFour();
    }

    public void renderFive() {
        OutlineUtil.renderFive();
    }

    public boolean shouldHurt() {
        return this.isEnabled() && isRendering && hurt.getValue();
    }

}
