package me.earth.earthhack.impl.modules.client.hud;

import net.minecraft.util.Formatting;
import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Complexity;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.*;
import me.earth.earthhack.impl.Earthhack;
import me.earth.earthhack.impl.event.listeners.ReceiveListener;
import me.earth.earthhack.impl.managers.Managers;
import me.earth.earthhack.impl.managers.render.TextRenderer;
import me.earth.earthhack.impl.modules.client.hud.arraylist.ArrayEntry;
import me.earth.earthhack.impl.modules.client.hud.modes.HudRainbow;
import me.earth.earthhack.impl.modules.client.hud.modes.Modules;
import me.earth.earthhack.impl.modules.client.hud.modes.PotionColor;
import me.earth.earthhack.impl.modules.client.hud.modes.Potions;
import me.earth.earthhack.impl.util.client.ModuleUtil;
import me.earth.earthhack.impl.util.math.MathUtil;
import me.earth.earthhack.impl.util.math.rotation.RotationUtil;
import me.earth.earthhack.impl.util.minecraft.DamageUtil;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.network.ServerUtil;
import me.earth.earthhack.impl.util.render.ColorHelper;
import me.earth.earthhack.impl.util.render.ColorUtil;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.pingbypass.modules.PbModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.Window;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.BrandCustomPayload;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.awt.*;
import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

// TODO: REWRITE?
public class HUD extends Module {
    public static final TextRenderer RENDERER = Managers.TEXT;

    protected final Setting<HudRainbow> colorMode =
            register(new EnumSetting<>("Rainbow", HudRainbow.None));
    protected final Setting<Color> color =
            register(new ColorSetting("Color", Color.WHITE));
    protected final Setting<Boolean> logo =
            register(new BooleanSetting("Logo", true));
    protected final Setting<Boolean> coordinates =
            register(new BooleanSetting("Coordinates", true));
    protected final Setting<Boolean> armor =
            register(new BooleanSetting("Armor", true));
    protected final Setting<Boolean> totems =
            register(new BooleanSetting("Totems", false));
    protected final Setting<Integer> totemsYOffset =
            register(new NumberSetting<>("Totems-Y-Offset", 0, -10, 10));
    protected final Setting<Integer> totemsXOffset =
            register(new NumberSetting<>("Totems-X-Offset", 0, -10, 10));
    protected final Setting<Modules> renderModules =
            register(new EnumSetting<>("Modules", Modules.Length));
    protected final Setting<Potions> potions =
            register(new EnumSetting<>("Potions", Potions.Move));
    protected final Setting<PotionColor> potionColor =
            register(new EnumSetting<>("PotionColor", PotionColor.Normal));
    protected final Setting<Boolean> shadow =
            register(new BooleanSetting("Shadow", true));
    protected final Setting<Boolean> ping =
            register(new BooleanSetting("Ping", false));
    protected final Setting<Boolean> speed =
            register(new BooleanSetting("Speed", false));
    protected final Setting<Boolean> fps =
            register(new BooleanSetting("FPS", false));
    protected final Setting<Boolean> tps =
            register(new BooleanSetting("TPS", false));
    protected final Setting<Boolean> currentTps =
            register(new BooleanSetting("CurrentTps", true));
    protected final Setting<Boolean> animations =
            register(new BooleanSetting("Animations", true));
    protected final Setting<Boolean> serverBrand =
            register(new BooleanSetting("ServerBrand", false));

    protected final Setting<Boolean> time =
        register(new BooleanSetting("Time", false));
    protected final Setting<String> timeFormat =
        register(new StringSetting("TimeFormat", "hh:mm:ss"));

    protected final Setting<Integer> textOffset =
            register(new NumberSetting<>("Offset", 2, 0, 10))
                .setComplexity(Complexity.Expert);

    protected final List<Map.Entry<String, Module>> modules = new ArrayList<>();

    protected final Map<Module, ArrayEntry> arrayEntries = new HashMap<>();
    protected final Map<Module, ArrayEntry> removeEntries = new HashMap<>();

    protected DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm:ss");
    protected Window resolution = mc.getWindow();
    protected int width;
    protected int height;
    protected float animationY = 0;
    private final Map<StatusEffect, Color> potionColorMap = new HashMap<>();
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.FEET,
        EquipmentSlot.LEGS,
        EquipmentSlot.CHEST,
        EquipmentSlot.HEAD
    };
    private DrawContext drawContext;
    private String serverBrandText = "";

    public HUD() {
        super("HUD", Category.Client);
        this.listeners.add(new ListenerRender(this));
        this.listeners.add(new ListenerPostKey(this));
        this.listeners.add(new ReceiveListener<>(CustomPayloadS2CPacket.class, e -> {
            if (e.getPacket().payload() instanceof BrandCustomPayload brand) {
                serverBrandText = brand.brand();
            }
        }));
        this.setData(new HUDData(this));
        potionColorMap.put(StatusEffects.SPEED.value(), new Color(124, 175, 198));
        potionColorMap.put(StatusEffects.SLOWNESS.value(), new Color(90, 108, 129));
        potionColorMap.put(StatusEffects.HASTE.value(), new Color(217, 192, 67));
        potionColorMap.put(StatusEffects.MINING_FATIGUE.value(), new Color(74, 66, 23));
        potionColorMap.put(StatusEffects.STRENGTH.value(), new Color(147, 36, 35));
        potionColorMap.put(StatusEffects.INSTANT_HEALTH.value(), new Color(67, 10, 9));
        potionColorMap.put(StatusEffects.INSTANT_DAMAGE.value(), new Color(67, 10, 9));
        potionColorMap.put(StatusEffects.JUMP_BOOST.value(), new Color(34, 255, 76));
        potionColorMap.put(StatusEffects.NAUSEA.value(), new Color(85, 29, 74));
        potionColorMap.put(StatusEffects.REGENERATION.value(), new Color(205, 92, 171));
        potionColorMap.put(StatusEffects.RESISTANCE.value(), new Color(153, 69, 58));
        potionColorMap.put(StatusEffects.FIRE_RESISTANCE.value(), new Color(228, 154, 58));
        potionColorMap.put(StatusEffects.WATER_BREATHING.value(), new Color(46, 82, 153));
        potionColorMap.put(StatusEffects.INVISIBILITY.value(), new Color(127, 131, 146));
        potionColorMap.put(StatusEffects.BLINDNESS.value(), new Color(31, 31, 35));
        potionColorMap.put(StatusEffects.NIGHT_VISION.value(), new Color(31, 31, 161));
        potionColorMap.put(StatusEffects.HUNGER.value(), new Color(88, 118, 83));
        potionColorMap.put(StatusEffects.WEAKNESS.value(), new Color(72, 77, 72));
        potionColorMap.put(StatusEffects.POISON.value(), new Color(78, 147, 49));
        potionColorMap.put(StatusEffects.WITHER.value(), new Color(53, 42, 39));
        potionColorMap.put(StatusEffects.HEALTH_BOOST.value(), new Color(248, 125, 35));
        potionColorMap.put(StatusEffects.ABSORPTION.value(), new Color(37, 82, 165));
        potionColorMap.put(StatusEffects.SATURATION.value(), new Color(248, 36, 35));
        potionColorMap.put(StatusEffects.GLOWING.value(), new Color(148, 160, 97));
        potionColorMap.put(StatusEffects.LEVITATION.value(), new Color(206, 255, 255));
        potionColorMap.put(StatusEffects.LUCK.value(), new Color(51, 153, 0));
        potionColorMap.put(StatusEffects.UNLUCK.value(), new Color(192, 164, 77));
        timeFormat.addObserver(e -> {
            if (!e.isCancelled()) {
                try {
                    formatter = DateTimeFormatter.ofPattern(e.getValue());
                } catch (IllegalArgumentException iae) {
                    ChatUtil.sendMessageScheduled(TextColor.RED + "Invalid DateTimeFormat: " + TextColor.WHITE + e.getValue());
                    formatter = DateTimeFormatter.ofPattern("hh:mm:ss");
                }
            }
        });
    }

    public int getArmorY() {
        int y;
        if (mc.player.isSubmergedIn(FluidTags.WATER)
                && mc.player.getAir() > 0
                && !mc.player.getAbilities().creativeMode) {
            y = 65;
        } else if (mc.player.getVehicle() != null
                && !mc.player.getAbilities().creativeMode) {
            if (mc.player.getVehicle()
                    instanceof LivingEntity) {
                LivingEntity entity =
                        (LivingEntity) mc.player.getVehicle();
                y = (int) (45
                        + Math.ceil((entity.getMaxHealth()
                        - 1.0F)
                        / 20.0F)
                        * 10);
            } else {
                y = 45;
            }
        } else if (mc.player.getAbilities().creativeMode) {
            y = mc.player.getVehicle() instanceof AbstractHorseEntity ? 45 : 38;
        } else {
            y = 55;
        }
        return y;
    }

    protected void renderLogo() {
        if (logo.getValue()) {
            renderText("3arthh4ck - " + Earthhack.VERSION, 2, 2);
        }
    }

    protected void renderModules() {
        int offset = 0;
        ClientPlayerEntity player;
        if (serverBrand.getValue() && (player = mc.player) != null) {
            String brand = "ServerBrand " + TextColor.GRAY + serverBrandText;
            renderText(brand, width - 2 - RENDERER.getStringWidth(brand), height - 2 - RENDERER.getStringHeightI() - offset - animationY);
            offset += RENDERER.getStringHeightI() + textOffset.getValue();
        }

        if (potions.getValue() == Potions.Text) {
            final ArrayList<StatusEffect> sorted = new ArrayList<>();
            for (final RegistryEntry<StatusEffect> entry : Registries.STATUS_EFFECT.getIndexedEntries()) {
                final StatusEffect potion = entry.value();
                if (potion != null) {
                    if (mc.player.hasStatusEffect(entry)) {
                        sorted.add(potion);
                    }
                }
            }
            sorted.sort(Comparator.comparingDouble(potion -> -RENDERER.getStringWidth(potion.getName().getString() + (mc.player.getStatusEffect(Registries.STATUS_EFFECT.getEntry(potion)).getAmplifier() > 0 ? " " + (mc.player.getStatusEffect(Registries.STATUS_EFFECT.getEntry(potion)).getAmplifier() + 1) : "") + Formatting.GRAY + " " + StatusEffectUtil.getDurationText(Objects.requireNonNull(mc.player.getStatusEffect(Registries.STATUS_EFFECT.getEntry(potion))), 1.0F, 20.0F).getString())));
            for (final StatusEffect potion : sorted) {
                final StatusEffectInstance effect = mc.player.getStatusEffect(Registries.STATUS_EFFECT.getEntry(potion));
                if (effect != null) {
                    final String label = potion.getName().getString() + (effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "") + Formatting.GRAY + " " + StatusEffectUtil.getDurationText(effect, 1.0F, 20.0F).getString();
                    final int x = width - 2 - RENDERER.getStringWidth(label);
                    renderPotionText(label, x, height - 2 - RENDERER.getStringHeightI() - offset - animationY, effect.getEffectType().value());
                    offset += RENDERER.getStringHeightI() + textOffset.getValue();
                }
            }
        }

        if (speed.getValue()) {
            String text = "Speed " + TextColor.GRAY + MathUtil.round(Managers.SPEED.getSpeed(), 2) + " km/h";
            renderText(text, width - 2 - RENDERER.getStringWidth(text), height - 2 - RENDERER.getStringHeightI() - offset - animationY);
            offset += RENDERER.getStringHeightI() + textOffset.getValue();
        }

        if (tps.getValue()) {
            String tps = "TPS " + TextColor.GRAY + MathUtil.round(Managers.TPS.getTps(), 2);
            if (currentTps.getValue())
            {
                tps += TextColor.WHITE + " [" + TextColor.GRAY + MathUtil.round(Managers.TPS.getCurrentTps(), 2) + TextColor.WHITE + "]";
            }

            renderText(tps, width - 2 - RENDERER.getStringWidth(tps), height - 2 - RENDERER.getStringHeightI() - offset - animationY);
            offset += RENDERER.getStringHeightI() + textOffset.getValue();
        }

        if (time.getValue()) {
            LocalDateTime time = LocalDateTime.now();
            String text;
            try {
                text = "Time " + TextColor.GRAY + formatter.format(time);
            } catch (DateTimeException e) {
                ModuleUtil.sendMessageWithAquaModule(this, TextColor.RED + "Can not render time: " + e.getMessage(), "time");
                text = "Time " + TextColor.GRAY + TextColor.RED + "Invalid";
            }

            renderText(text, width - 2 - RENDERER.getStringWidth(text), height - 2 - RENDERER.getStringHeightI() - offset - animationY);
            offset += RENDERER.getStringHeightI() + textOffset.getValue();
        }

        if (fps.getValue()) {
            String fps = "FPS " + TextColor.GRAY + mc.getCurrentFps();
            renderText(fps, width - 2 - RENDERER.getStringWidth(fps), height - 2 - RENDERER.getStringHeightI() - offset - animationY);
            offset += RENDERER.getStringHeightI() + textOffset.getValue();
        }

        if (ping.getValue()) {
            String ping = "Ping " + TextColor.GRAY + ServerUtil.getPing();
            renderText(ping, width - 2 - RENDERER.getStringWidth(ping), height - 2 - RENDERER.getStringHeightI() - offset - animationY);
        }

        if (coordinates.getValue()) {
            final long x = Math.round(mc.player.getX());
            final long y = Math.round(mc.player.getY());
            final long z = Math.round(mc.player.getZ());
            final String coords = mc.world.getRegistryKey() == World.NETHER ? String.format(Formatting.FORMATTING_CODE_PREFIX + "7%s " + Formatting.FORMATTING_CODE_PREFIX + "f[%s]" + Formatting.FORMATTING_CODE_PREFIX + "8, " + Formatting.FORMATTING_CODE_PREFIX + "7%s" + Formatting.FORMATTING_CODE_PREFIX + "8, " + Formatting.FORMATTING_CODE_PREFIX + "7%s " + Formatting.FORMATTING_CODE_PREFIX + "f[%s]", x, x * 8, y, z, z * 8) : (mc.world.getRegistryKey() == World.OVERWORLD ? String.format(Formatting.FORMATTING_CODE_PREFIX + "f%s " + Formatting.FORMATTING_CODE_PREFIX + "7[%s]" + Formatting.FORMATTING_CODE_PREFIX + "8, " + Formatting.FORMATTING_CODE_PREFIX + "f%s" + Formatting.FORMATTING_CODE_PREFIX + "8, " + Formatting.FORMATTING_CODE_PREFIX + "f%s " + Formatting.FORMATTING_CODE_PREFIX + "7[%s]",
                    x,
                    x / 8,
                    y,
                    z,
                    z / 8) : String.format(Formatting.FORMATTING_CODE_PREFIX + "f%s" + Formatting.FORMATTING_CODE_PREFIX + "8, " + Formatting.FORMATTING_CODE_PREFIX + "f%s" + Formatting.FORMATTING_CODE_PREFIX + "8, " + Formatting.FORMATTING_CODE_PREFIX + "f%s", x, y, z));
            renderText(coords, 2, height - 2 - RENDERER.getStringHeightI() - animationY);
            final String dir = RotationUtil.getDirection4D(false);
            renderText(dir, 2, height - 3 - RENDERER.getStringHeightI() * 2 - animationY);
        }

        if (totems.getValue()) {
            int width = resolution.getScaledWidth();
            int height = resolution.getScaledHeight();
            int totems = InventoryUtil.getCount(Items.TOTEM_OF_UNDYING);

            if (totems > 0) {
                int x = width / 2 - (totemsXOffset.getValue()) - 7;
                int y = height - (totemsYOffset.getValue()) - getArmorY();
                if (drawContext != null) {
                    drawContext.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), x, y);
                }
                String text = String.valueOf(totems);
                renderText(text, x + 17 - RENDERER.getStringWidth(text), y + 9);
            }
        }
        renderArmor();

        if (renderModules.getValue() != Modules.None) {
            boolean move = potions.getValue() == Potions.Move && !mc.player.getStatusEffects().isEmpty();
            int j = move ? 2 : 0;
            int o = move ? 5 : 2;
            int moduleOffset = Managers.TEXT.getStringHeightI() + textOffset.getValue();
            if (animations.getValue()) {
                for (Map.Entry<String, Module> module : modules) {
                    if (isArrayMember(module.getValue()))
                        continue;
                    getArrayEntries().put(module.getValue(), new ArrayEntry(module.getValue()));
                    if (!(module.getValue() instanceof PbModule)) {
                        getArrayEntries()
                            .entrySet()
                            .removeIf(m -> m.getKey() instanceof PbModule
                                && Objects.equals(
                                    ((PbModule) m.getKey()).getModule(),
                                    module.getValue()));
                    }
                }

                Map<Module, ArrayEntry> arrayEntriesSorted;
                if (renderModules.getValue() == Modules.Length) {
                    arrayEntriesSorted = getArrayEntries().entrySet().stream().sorted(Comparator.comparingDouble(entry -> Managers.TEXT.getStringWidth(ModuleUtil.getHudName(entry.getKey())) * -1)).collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (e1, e2) -> e1,
                            LinkedHashMap::new));
                } else {
                    arrayEntriesSorted = getArrayEntries().entrySet().stream().sorted(Comparator.comparing(entry -> ModuleUtil.getHudName(entry.getKey()))).collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (e1, e2) -> e1,
                            LinkedHashMap::new));
                }
                for (ArrayEntry arrayEntry : arrayEntriesSorted.values()) {
                    arrayEntry.drawArrayEntry(width - 2, o + j * moduleOffset);
                    j++;
                }
                getRemoveEntries().forEach((key, value) -> getArrayEntries().remove(key));
                getRemoveEntries().clear();
            } else {
                for (Map.Entry<String, Module> module : modules) {
                    renderText(module.getKey(), width - 2 - RENDERER.getStringWidth(module.getKey()), o + j * moduleOffset);
                    j++;
                }
            }
        }
    }

    private void renderArmor() {
        if (armor.getValue()) {
            int x = 15;
            for (int i = 3; i >= 0; i--) {
                ItemStack stack = mc.player.getEquippedStack(ARMOR_SLOTS[i]);
                if (!stack.isEmpty()) {
                    int y = getArmorY();
                    final float percent = DamageUtil.getPercent(stack) / 100.0f;
                    if (drawContext != null) {
                        drawContext.getMatrices().pushMatrix();
                        drawContext.getMatrices().scale(0.625F, 0.625F);
                    }
                    Managers.TEXT.drawStringWithShadow(
                            ((int) (percent * 100.0f)) + "%", (((width >> 1) + x + 1) * 1.6F), (height - y - 3) * 1.6F, ColorHelper.toColor(percent * 120.0f, 100.0f, 50.0f, 1.0f).getRGB());
                    if (drawContext != null) {
                        drawContext.getMatrices().popMatrix();
                    }
                    if (drawContext != null) {
                        drawContext.drawItem(stack, width / 2 + x, height - y);
                        drawContext.drawStackOverlay(mc.textRenderer, stack, width / 2 + x, height - y);
                    }
                    x += 18;
                }
            }
        }
    }

    public void renderText(String text, float x, float y) {
        String colorCode = colorMode.getValue().getColor();
        RENDERER.drawStringWithShadow(colorCode + text,
                x,
                y,
                colorMode.getValue() == HudRainbow.None
                        ? color.getValue().getRGB()
                        : (colorMode.getValue() == HudRainbow.Static ? (ColorUtil.staticRainbow((y + 1) * 0.89f, color.getValue())) : 0xffffffff));
    }

    public void renderPotionText(String text, float x, float y, StatusEffect potion) {
        String colorCode = potionColor.getValue() == PotionColor.Normal ? "" : colorMode.getValue().getColor();
        Color effectColor = potionColorMap.get(potion);
        // Effects added after 1.8.5 have no entry in the archived colour map.
        // Keep the mapped colours untouched and fall back to the effect's own
        // colour instead of dereferencing null.
        int rgb = potionColor.getValue() == PotionColor.Normal
                ? (effectColor != null
                    ? effectColor.getRGB()
                    : 0xFF000000 | potion.getColor())
                : (colorMode.getValue() == HudRainbow.None
                    ? color.getValue().getRGB()
                    : (colorMode.getValue() == HudRainbow.Static
                        ? ColorUtil.staticRainbow((y + 1) * 0.89f, color.getValue())
                        : 0xffffffff));
        RENDERER.drawStringWithShadow(colorCode + text, x, y, rgb);
    }


    public DrawContext getDrawContext() {
        return drawContext;
    }

    public void setDrawContext(DrawContext drawContext) {
        this.drawContext = drawContext;
    }

    public Map<Module, ArrayEntry> getArrayEntries() {
        return arrayEntries;
    }

    public Map<Module, ArrayEntry> getRemoveEntries() {
        return removeEntries;
    }

    protected boolean isArrayMember(Module module) {
        return getArrayEntries().containsKey(module)
            || module instanceof PbModule
               && getArrayEntries().containsKey(((PbModule) module)
                                                    .getModule());
    }

}
