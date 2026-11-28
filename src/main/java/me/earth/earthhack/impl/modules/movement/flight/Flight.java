package me.earth.earthhack.impl.modules.movement.flight;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.EnumSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.core.ducks.entity.IEntityPlayer;
import me.earth.earthhack.impl.modules.movement.flight.mode.FlightMode;
import me.earth.earthhack.impl.util.network.PacketUtil;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.entity.effect.StatusEffectInstance;

//TODO: more modes and check bugs idk
public class Flight extends Module {
    protected final Setting<FlightMode> mode =
            register(new EnumSetting<>("Mode", FlightMode.Normal));
    protected final Setting<Double> speed =
            register(new NumberSetting<>("Speed", 2.5, 0.0, 50.0));
    protected final Setting<Boolean> animation =
            register(new BooleanSetting("Animation", true));
    protected final Setting<Boolean> damage =
            register(new BooleanSetting("Damage", false));
    protected final Setting<Boolean> antiKick =
            register(new BooleanSetting("AntiKick", true));
    protected final Setting<Boolean> glide =
            register(new BooleanSetting("Glide", true));
    protected final Setting<Double> glideSpeed =
            register(new NumberSetting<>("Glide-Speed", 0.03126, -2.0, 2.0));
    protected final Setting<Double> aacY =
            register(new NumberSetting<>("AAC-Y", 0.83, 0.0, 10.0));

    protected int counter;
    protected int antiCounter;

    protected int constantiamStage;
    protected int constantiamTicks;
    protected double moveSpeed;
    protected int stage;
    protected int ticks;
    protected double y;

    protected int constNewStage;
    protected int constNewTicks;
    protected double constNewOffset;
    protected double constY;
    protected double constMovementSpeed;
    protected double lastDist;

    protected boolean clipped;
    protected int oHareCounter, oHareLevel;
    protected double oHareMoveSpeed, oHareLastDist;

    public Flight() {
        super("Flight", Category.Movement);
        this.listeners.add(new ListenerTick(this));
        this.listeners.add(new ListenerOnground(this));
        this.listeners.add(new ListenerMove(this));
        this.listeners.add(new ListenerMotion(this));
        this.listeners.addAll(new ListenerPlayerPacket(this).getListeners());
        this.setData(new FlightData(this));
    }

    @Override
    public String getDisplayInfo() {
        return mode.getValue().toString();
    }

    @Override
    protected void onEnable() {
        constantiamStage = 0;
        constantiamTicks = 0;
        moveSpeed = 0.0;

        constNewStage = 0;
        constNewTicks = 0;
        constY = 0.0d;
        constMovementSpeed = 0.0;
        oHareLevel = 1;
        oHareMoveSpeed = 0.1D;
        oHareLastDist = 0.0D;

        if (damage.getValue()) {
            damage();
        }

        if (mode.getValue() == FlightMode.Constantiam) {
            PacketUtil.doY(mc.player.getY() + 0.22534, false);
            PacketUtil.doY(mc.player.getY() + 0.04534, false);
        }

        if (mode.getValue() == FlightMode.ConstoHareFast && mc.player != null && mc.player.isOnGround()) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.40245f, mc.player.getVelocity().z);
        }
    }

    @Override
    protected void onDisable() {
        if (mode.getValue() == FlightMode.Jump && mc.player != null) {
            counter = 0;
            ((IEntityPlayer) mc.player).resetJumpMovementFactor();
        }

        if (mode.getValue() == FlightMode.ConstantiamNew) {
            mc.player.setPos(mc.player.getX(), mc.player.getY() + constY, mc.player.getZ());
        }
        if (mode.getValue() == FlightMode.ConstoHare && mc.player != null) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, mc.player.getVelocity().z);
            mc.player.setVelocity(mc.player.getVelocity().x, mc.player.getVelocity().y, 0);
            oHareLevel = 0;
            oHareCounter = 0;
            oHareMoveSpeed = 0.1D;
            oHareLastDist = 0.0D;
        }
    }

    public static void damage() {
        double offset = 0.0625;
        if (mc.player != null && mc.player.isOnGround()) {
            for (int i = 0; i <= (4 / offset); i++) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.getX(),
                        mc.player.getY() + offset, mc.player.getZ(), false, mc.player.horizontalCollision));
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(mc.player.getX(),
                        mc.player.getY(), mc.player.getZ(), (i == (4 / offset)), mc.player.horizontalCollision));
            }
        }
    }

    public static float getMaxFallDist() {
        StatusEffectInstance potioneffect = mc.player.getStatusEffect(StatusEffects.JUMP_BOOST);
        int f = potioneffect != null ? potioneffect.getAmplifier() + 1 : 0;
        return (float) (mc.player.getSafeFallDistance() + f);
    }

}
