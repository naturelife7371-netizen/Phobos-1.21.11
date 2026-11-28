package me.earth.earthhack.impl.modules.movement.fakefly;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.util.client.SimpleData;
import me.earth.earthhack.impl.util.math.StopWatch;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.util.PlayerInput;

/**
 * Fast elytra + firework boost flight. Requires a real elytra in the chest
 * slot; it only makes the rocket boosts much more frequent than manual use.
 */
public class FakeFly extends Module
{
    protected final Setting<Double> fireworkDelay =
        register(new NumberSetting<>("FireworkDelay", 10.0, 0.0, 1000.0));
    protected final Setting<Boolean> autoStart =
        register(new BooleanSetting("AutoStart", true));
    protected final Setting<Boolean> requireElytra =
        register(new BooleanSetting("RequireElytra", true));
    protected final Setting<Boolean> customPitch =
        register(new BooleanSetting("CustomPitch", false));
    protected final Setting<Double> pitch =
        register(new NumberSetting<>("Pitch", 0.0, -90.0, 90.0));
    protected final Setting<Boolean> switchBack =
        register(new BooleanSetting("SwitchBack", true));

    protected final StopWatch rocketTimer = new StopWatch();

    public FakeFly()
    {
        super("FakeFly", Category.Movement);
        this.listeners.add(new ListenerMotion(this));
        SimpleData data = new SimpleData(this,
            "Elytra flight with very fast firework boosts.");
        data.register(fireworkDelay, "Delay between firework boosts, in ms.");
        data.register(autoStart, "Starts gliding when a jump is pressed.");
        data.register(requireElytra, "Only works with a real elytra equipped.");
        data.register(customPitch, "Uses the Pitch setting while gliding.");
        data.register(switchBack, "Switches back to the old slot after a rocket.");
        this.setData(data);
    }

    /** Sends a jump input so the server starts elytra gliding. */
    public void sendFallPacket()
    {
        if (mc.player == null)
        {
            return;
        }

        PlayerInput current = mc.player.input.playerInput;
        mc.player.networkHandler.sendPacket(new PlayerInputC2SPacket(
            new PlayerInput(current.forward(), current.backward(),
                            current.left(), current.right(),
                            true, current.sneak(), current.sprint())));
    }
}
