package me.earth.earthhack.impl.modules.player.spectate;

import me.earth.earthhack.api.command.Completer;
import me.earth.earthhack.api.command.PossibleInputs;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.util.TextUtil;
import me.earth.earthhack.impl.core.ducks.entity.IEntityNoInterp;
import me.earth.earthhack.impl.util.client.ModuleUtil;
import me.earth.earthhack.impl.util.client.SimpleData;
import me.earth.earthhack.impl.util.helpers.command.CustomCommandModule;
import me.earth.earthhack.impl.util.helpers.command.CustomCompleterResult;
import me.earth.earthhack.impl.util.helpers.disabling.DisablingModule;
import me.earth.earthhack.impl.util.minecraft.PlayerUtil;
import me.earth.earthhack.impl.util.text.ChatUtil;
import me.earth.earthhack.impl.util.text.TextColor;
import me.earth.earthhack.impl.util.thread.LookUpUtil;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.input.KeyboardInput;

public class Spectate extends DisablingModule implements CustomCommandModule
{
    protected final Setting<Boolean> stopMove =
        register(new BooleanSetting("NoMove", true));
    protected final Setting<Boolean> rotate =
        register(new BooleanSetting("Rotate", true));
    protected final Setting<Boolean> playerRotations =
        register(new BooleanSetting("Spectator-Rotate", false));

    protected EntityPlayerNoInterp fakePlayer;
    protected EntityPlayerNoInterp render;
    protected net.minecraft.client.input.Input input;

    protected PlayerEntity player;
    protected boolean spectating;

    public Spectate()
    {
        super("Spectate", Category.Player);
        this.listeners.add(new ListenerUpdate(this));
        this.listeners.add(new ListenerAttack(this));
        this.listeners.add(new ListenerMotion(this));
        this.listeners.add(new ListenerMove(this));
        this.listeners.add(new ListenerRemove(this));
        this.listeners.add(new ListenerAnimation(this));
        this.setData(new SimpleData(this, "FreeCam but more Vanilla."));
    }

    @Override
    public String getDisplayInfo()
    {
        if (spectating)
        {
            PlayerEntity thePlayer = player;
            return thePlayer != null ? thePlayer.getName().getString() : null;
        }

        return null;
    }

    @Override
    public boolean execute(String[] args)
    {
        if (args.length == 2 && mc.world != null && mc.player != null)
        {
            PlayerEntity player = null;
            for (PlayerEntity p : mc.world.getPlayers())
            {
                if (p != null && args[1].equalsIgnoreCase(p.getName().getString()))
                {
                    player = p;
                    break;
                }
            }

            if (player != null)
            {
                specate(player);
                ModuleUtil.sendMessage(this,
                    TextColor.GREEN + "Now spectating: " + player.getName().getString());
                return true;
            }
            else
            {
                Setting<?> setting = this.getSetting(args[1]);
                if (setting == null)
                {
                    ChatUtil.sendMessage(TextColor.RED
                            + "Could not find setting or player "
                            + TextColor.WHITE
                            + args[1]
                            + TextColor.RED
                            + " in the Spectate module.");
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean getInput(String[] args, PossibleInputs inputs)
    {
        if (args.length == 1)
        {
            inputs.setCompletion(
                        TextUtil.substring(this.getName(), args[0].length()))
                  .setRest(" <setting/player> <value>");
            return true;
        }

        if (args.length != 2)
        {
            return false;
        }

        String next = LookUpUtil.findNextPlayerName(args[1]);
        if (next != null)
        {
            inputs.setCompletion(TextUtil.substring(next, args[1].length()));
            return true;
        }

        return false;
    }

    @Override
    public CustomCompleterResult complete(Completer completer)
    {
        if (!completer.isSame() && completer.getArgs().length == 2)
        {
            String player =
                LookUpUtil.findNextPlayerName(completer.getArgs()[1]);

            if (player != null)
            {
                return CustomCompleterResult.SUPER;
            }
        }

        return CustomCompleterResult.PASS;
    }

    @Override
    protected void onEnable()
    {
        setRenderChunksMany(false);
        if (mc.player == null || mc.world == null)
        {
            this.disable();
            return;
        }

        // baritone could set this to its PlayerMovementInput
        if (mc.player.input instanceof KeyboardInput)
        {
            mc.player.input = new net.minecraft.client.input.Input();
        }

        input = new KeyboardInput(mc.options);

        render = new EntityPlayerNoInterp(mc.world);
        render.copyPositionAndRotation(mc.player);
        copyInventory(mc.player, render);
        render.setBoundingBox(mc.player.getBoundingBox());
        render.resetPositionToBoundingBox();

        fakePlayer = new EntityPlayerNoInterp(mc.world);
        fakePlayer.copyPositionAndRotation(mc.player);
        copyInventory(mc.player, fakePlayer);

        mc.world.addEntity(fakePlayer);
        PlayerUtil.FAKE_PLAYERS.put(-10000, fakePlayer);
        reloadEntityShader();
    }

    @Override
    protected void onDisable()
    {
        setRenderChunksMany(true);
        ClientPlayerEntity playerSP = mc.player;
        if (playerSP != null)
        {
            // baritone
            net.minecraft.client.input.Input input = playerSP.input;
            if (input != null && input.getClass() == net.minecraft.client.input.Input.class)
            {
                mc.execute(() ->
                {
                    playerSP.input =
                            new KeyboardInput(mc.options);
                });
            }
        }

        PlayerEntity specPlayer = player;
        if (spectating)
        {
            if (specPlayer != null)
            {
                ((IEntityNoInterp) specPlayer).setNoInterping(true);
            }

            this.spectating = false;
        }

        mc.execute(() ->
        {
            player = null;
        });

        if (mc.world != null)
        {
            mc.execute(() ->
            {
                if (mc.world != null)
                {
                    this.player = null;
                    if (fakePlayer != null)
                    {
                        fakePlayer.remove(net.minecraft.entity.Entity.RemovalReason.DISCARDED);
                        PlayerUtil.FAKE_PLAYERS.remove(fakePlayer.getId());
                        fakePlayer = null;
                    }
                }
            });
        }
    }

    public boolean shouldTurn()
    {
        return !spectating || player == null || playerRotations.getValue();
    }

    public void specate(PlayerEntity player)
    {
        if (this.isEnabled())
        {
            this.disable();
        }

        this.spectating = true;
        this.player = player;

        ((IEntityNoInterp) player).setNoInterping(false);

        this.enable();
    }

    public PlayerEntity getRender()
    {
        return spectating ? (player == null ? mc.player : player) : render;
    }

    public PlayerEntity getFake()
    {
        return fakePlayer;
    }

    /**
     * PlayerEntity.inventory and playerScreenHandler are final in Yarn
     * 1.21.11, so the original object sharing is reproduced by copying every
     * stack into the fake entity's own inventory.
     */
    private static void copyInventory(PlayerEntity from, PlayerEntity to)
    {
        net.minecraft.entity.player.PlayerInventory source = from.getInventory();
        net.minecraft.entity.player.PlayerInventory target = to.getInventory();
        for (int i = 0; i < source.size(); i++)
        {
            target.setStack(i, source.getStack(i).copy());
        }
    }

    /**
     * Yarn 1.21.11 removed MinecraftClient.renderChunksMany and
     * GameRenderer.loadEntityShader. Reflection keeps the original toggles
     * effective on mappings that still expose them.
     */
    private static void setRenderChunksMany(boolean value)
    {
        try
        {
            java.lang.reflect.Field field = mc.getClass()
                    .getDeclaredField("renderChunksMany");
            field.setAccessible(true);
            field.setBoolean(mc, value);
        }
        catch (ReflectiveOperationException ignored)
        {
            // Field is absent in this mapping version.
        }
    }

    private static void reloadEntityShader()
    {
        try
        {
            java.lang.reflect.Method method = Class
                    .forName("net.minecraft.client.render.GameRenderer")
                    .getMethod("loadEntityShader", net.minecraft.client.render.entity.EntityRenderer.class);
            method.invoke(null, new Object[] { null });
        }
        catch (Exception ignored)
        {
            // Method is absent in this mapping version.
        }
    }

}
