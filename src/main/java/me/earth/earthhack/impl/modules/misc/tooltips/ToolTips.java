package me.earth.earthhack.impl.modules.misc.tooltips;

import me.earth.earthhack.api.module.Module;
import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BindSetting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.util.bind.Bind;
import me.earth.earthhack.impl.modules.misc.tooltips.util.TimeStack;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ToolTips extends Module
{
    public static final Identifier SHULKER_GUI_TEXTURE =
            Identifier.of("minecraft", "textures/gui/container/shulker_box.png");
    public static final Identifier MAP =
            Identifier.of("minecraft", "textures/map/map_background.png");

    protected final Setting<Boolean> shulkers   =
            register(new BooleanSetting("Shulkers", true));
    protected final Setting<Boolean> maps       =
            register(new BooleanSetting("Maps", true));
    protected final Setting<Boolean> shulkerSpy =
            register(new BooleanSetting("ShulkerSpy", true));
    protected final Setting<Boolean> own        =
            register(new BooleanSetting("Own", true));
    protected final Setting<Bind> peekBind      =
            register(new BindSetting("PeekBind", Bind.fromKey(
                    InputUtil.fromTranslationKey(
                            mc.options.sneakKey.getBoundKeyTranslationKey())
                            .getCode())));

    protected final Map<String, TimeStack> spiedPlayers =
            new ConcurrentHashMap<>();

    public ToolTips()
    {
        super("ToolTips", Category.Misc);
        this.listeners.add(new ListenerToolTip(this));
        this.listeners.add(new ListenerTick(this));
        this.listeners.add(new ListenerRender2D(this));
        this.listeners.add(new ListenerWorldClient(this));
        this.listeners.add(new ListenerLogout(this));
        this.listeners.add(new ListenerPostToolTip(this));
        this.setData(new ToolTipsData(this));
    }

    public boolean drawShulkerToolTip(ItemStack stack,
                                      int x,
                                      int y,
                                      String name)
    {
        if (stack == null || !(stack.getItem() instanceof BlockItem)
                || !(((BlockItem) stack.getItem()).getBlock()
                        instanceof ShulkerBoxBlock))
        {
            return false;
        }

        ContainerComponent component = stack.get(DataComponentTypes.CONTAINER);
        if (component == null)
        {
            return false;
        }

        DrawContext context = RenderAdapter.guiEvent() == null
                ? null
                : RenderAdapter.context();
        if (context == null)
        {
            return false;
        }

        drawTexture(context, SHULKER_GUI_TEXTURE, x, y, 0, 0, 176, 16);
        drawTexture(context, SHULKER_GUI_TEXTURE, x, y + 16, 0, 16, 176, 57);
        drawTexture(context, SHULKER_GUI_TEXTURE, x, y + 70, 0, 160, 176, 8);

        context.drawTextWithShadow(mc.textRenderer,
                Text.literal(name == null
                        ? stack.getName().getString()
                        : name),
                x + 8,
                y + 6,
                0xffffffff);

        DefaultedList<ItemStack> items =
                DefaultedList.ofSize(27, ItemStack.EMPTY);
        component.copyTo(items);
        for (int i = 0; i < items.size(); i++)
        {
            int iX = x + (i % 9) * 18 + 8;
            int iY = y + (i / 9) * 18 + 18;
            ItemStack itemStack = items.get(i);
            context.drawItem(itemStack, iX, iY);
            context.drawStackOverlay(mc.textRenderer, itemStack, iX, iY);
        }

        return true;
    }

    private static void drawTexture(DrawContext context,
                                    Identifier texture,
                                    int x, int y,
                                    int u, int v,
                                    int width, int height)
    {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, texture,
                x, y, u / 256.0F, v / 256.0F,
                width, height, 256, 256);
    }

    public void displayInventory(ItemStack stack, String name)
    {
        try
        {
            Item item = stack.getItem();
            if (!(item instanceof BlockItem))
            {
                return;
            }

            Block block = ((BlockItem) item).getBlock();
            ShulkerBoxBlockEntity entityBox = new ShulkerBoxBlockEntity(
                    BlockPos.ORIGIN, block.getDefaultState());

            ContainerComponent component =
                    stack.get(DataComponentTypes.CONTAINER);
            if (component != null)
            {
                DefaultedList<ItemStack> items =
                        DefaultedList.ofSize(entityBox.size(), ItemStack.EMPTY);
                component.copyTo(items);
                for (int i = 0; i < items.size(); i++)
                {
                    entityBox.setStack(i, items.get(i).copy());
                }
            }

            Text title = Text.literal(name == null
                    ? stack.getName().getString()
                    : name);
            mc.player.openHandledScreen(
                    new SimpleNamedScreenHandlerFactory(
                            (syncId, inventory, player) ->
                                    new ShulkerBoxScreenHandler(
                                            syncId, inventory, entityBox),
                            title));
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public ItemStack getStack(String name)
    {
        TimeStack stack = spiedPlayers.get(name.toLowerCase());
        if (stack != null)
        {
            return stack.getStack();
        }

        return null;
    }

    public Set<String> getPlayers()
    {
        return spiedPlayers.keySet();
    }

}
