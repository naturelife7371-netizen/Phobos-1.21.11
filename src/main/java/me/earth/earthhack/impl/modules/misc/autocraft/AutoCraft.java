package me.earth.earthhack.impl.modules.misc.autocraft;

import me.earth.earthhack.api.module.util.Category;
import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.setting.settings.BooleanSetting;
import me.earth.earthhack.api.setting.settings.NumberSetting;
import me.earth.earthhack.impl.util.helpers.blocks.BlockPlacingModule;
import me.earth.earthhack.impl.util.math.RayTraceUtil;
import me.earth.earthhack.impl.util.math.StopWatch;
import me.earth.earthhack.impl.util.minecraft.InventoryUtil;
import me.earth.earthhack.impl.util.minecraft.blocks.BlockUtil;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class AutoCraft extends BlockPlacingModule
{
    protected final Setting<Integer> delay =
            register(new NumberSetting<>("Delay", 50, 0, 500));
    protected final Setting<Integer> clickDelay =
            register(new NumberSetting<>("ClickDelay", 50, 0, 500));
    protected final Setting<Boolean> placeTable =
            register(new BooleanSetting("PlaceTable", false));
    protected final Setting<Boolean> craftTable =
            register(new BooleanSetting("CraftTable", false));
    protected final Setting<Boolean> moveTable =
            register(new BooleanSetting("MoveTable", false));
    protected final Setting<Float> tableRange =
            register(new NumberSetting<>("TableRange", 6.0f, 1.0f, 8.0f));

    public AutoCraft()
    {
        super("AutoCraft", Category.Misc);
        this.listeners.add(new ListenerTick(this));
        this.listeners.add(new ListenerMotion(this));
    }

    private final Queue<CraftTask> taskQueue = new ConcurrentLinkedDeque<>();
    protected CraftTask currentTask;
    protected CraftTask lastTask;
    protected final StopWatch delayTimer = new StopWatch();
    protected final StopWatch clickDelayTimer = new StopWatch();
    protected boolean shouldTable = false;

    protected void onEnable()
    {
        delayTimer.reset();
        clickDelayTimer.reset();
        // submit(new CraftTask("crafting_table", 1));
        submit(new CraftTask("furnace", 1));
    }

    public BlockPos getCraftingTable() {
        AtomicReference<BlockPos> craftingTable = new AtomicReference<>();
        BlockUtil.sphere(tableRange.getValue(), (pos ->
        {
            if (mc.world.getBlockState(pos).getBlock() == Blocks.CRAFTING_TABLE)
            {
                craftingTable.set(pos);
            }
            return false;
        }));
        return craftingTable.get();
    }

    public BlockPos getCraftingTableBlock() {
        Set<BlockPos> positions = new HashSet<>();
        BlockUtil.sphere(tableRange.getValue(), (pos ->
        {
            if (mc.world.getBlockState(pos).isReplaceable()
                    && entityCheck(pos)) {
                positions.add(pos);
            }
            return false;
        }));
        return positions.stream().sorted(Comparator.comparingInt(pos -> safety(pos) * -1)).collect(Collectors.toList()).get(0);
    }

    public void submit(CraftTask task)
    {
        taskQueue.add(task);
    }

    public CraftTask dequeue()
    {
        return taskQueue.poll();
    }

    private int safetyFactor(BlockPos pos)
    {
        return safety(pos) + safety(pos.up());
    }

    private int safety(BlockPos pos)
    {
        int safety = 0;
        for (Direction facing : Direction.values()) {
            if (!mc.world.getBlockState(pos.offset(facing)).isReplaceable()) {
                safety++;
            }
        }
        return safety;
    }

    /** 1.12 carried block position + side + offsets; 1.21 carries one BlockHitResult. */
    protected static BlockHitResult getBlockHitResult(BlockPos pos, HitResult ray)
    {
        float[] f = RayTraceUtil.hitVecToPlaceVec(pos, ray.getPos());
        BlockHitResult hit = (BlockHitResult) ray;
        return new BlockHitResult(
                new Vec3d(pos.getX() + f[0],
                          pos.getY() + f[1],
                          pos.getZ() + f[2]),
                hit.getSide(),
                hit.getBlockPos(),
                hit.isInsideBlock());
    }

    public static class SlotEntry
    {
        private final int guiSlot;
        private final int inventorySlot;

        public SlotEntry(int guiSlot, int inventorySlot)
        {
            this.guiSlot = guiSlot;
            this.inventorySlot = inventorySlot;
        }

        public int getSlot()
        {
            return guiSlot;
        }

        public int getInventorySlot()
        {
            return inventorySlot;
        }
    }

    public static class CraftTask
    {
        private final Recipe<?> recipe;
        private List<SlotEntry> entryList;
        private final boolean inTable;
        protected int runs;
        protected int step = 0;

        public CraftTask(String recipeName, int runs)
        {
            this(Objects.requireNonNull(
                    mc.world.getRegistryManager()
                            .getOrThrow(RegistryKeys.RECIPE)
                            .get(Identifier.of(recipeName))), runs);
        }

        public CraftTask(Recipe<?> recipe, int runs)
        {
            this.recipe = recipe;
            entryList = new ArrayList<>();
            // IRecipe#canFit(2,2) was removed. Shaped recipes wider/taller
            // than 2x2 are the exact set that needs a crafting table.
            inTable = recipe instanceof ShapedRecipe shaped
                    ? shaped.getWidth() > 2 || shaped.getHeight() > 2
                    : recipe instanceof ShapelessRecipe shapeless
                        && shapeless.getIngredientPlacement()
                                    .getIngredients().size() > 4;
            this.runs = runs;

            int i = 1;
            for (Optional<Ingredient> optional : getIngredients(recipe))
            {
                if (optional.isPresent())
                {
                    Ingredient stack = optional.get();
                    int inventorySlot = InventoryUtil.findInInventory(
                            itemStack -> stack.getMatchingItems()
                                    .anyMatch(entry -> entry.value()
                                            == itemStack.getItem()),
                            false);
                    entryList.add(new SlotEntry(i, inventorySlot));
                    i++;
                }
            }
        }

        private static List<Optional<Ingredient>> getIngredients(Recipe<?> recipe)
        {
            return recipe.getIngredientPlacement().getIngredients().stream()
                    .map(Optional::ofNullable)
                    .toList();
        }

        public void updateSlots() {
            int i = 1;
            List<SlotEntry> entries = new ArrayList<>();
            for (Optional<Ingredient> optional : getIngredients(recipe))
            {
                if (optional.isPresent())
                {
                    Ingredient stack = optional.get();
                    int inventorySlot;
                    if (mc.currentScreen instanceof CraftingScreen)
                    {
                        inventorySlot = InventoryUtil.findInCraftingTable(
                                ((HandledScreen<?>) mc.currentScreen)
                                        .getScreenHandler(),
                                itemStack -> stack.getMatchingItems()
                                        .anyMatch(entry -> entry.value()
                                                == itemStack.getItem()));
                    }
                    else
                    {
                        inventorySlot = InventoryUtil.findInInventory(
                                itemStack -> stack.getMatchingItems()
                                        .anyMatch(entry -> entry.value()
                                                == itemStack.getItem()),
                                false);
                    }
                    if (inventorySlot != -1)
                    {
                        entries.add(new SlotEntry(i, inventorySlot));
                    }
                    i++;
                }
            }
            entryList = entries;
        }

        public Recipe<?> getRecipe()
        {
            return recipe;
        }

        public List<SlotEntry> getSlotToSlotMap()
        {
            return entryList;
        }

        public boolean isInTable()
        {
            return inTable;
        }

        public int getStep()
        {
            return step;
        }

        public void setStep(int step)
        {
            this.step = step;
        }

        public int getRuns()
        {
            return runs;
        }

        public void setRuns(int runs)
        {
            this.runs = runs;
        }
    }

}
