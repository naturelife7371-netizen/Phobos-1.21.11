package me.earth.earthhack.impl.core.ducks;

import net.minecraft.client.render.RenderTickCounter;

/**
 * Duck interface for {@link net.minecraft.client.MinecraftClient}.
 */
public interface IMinecraft
{
    /**
     * Accessor for the legacy right-click delay. In 1.21.11 this is
     * {@code MinecraftClient.itemUseCooldown}.
     *
     * @return mc.itemUseCooldown.
     */
    int getRightClickDelay();

    /**
     * Accessor for the legacy right-click delay. In 1.21.11 this is
     * {@code MinecraftClient.itemUseCooldown}.
     *
     * @param delay the value to set the timer to.
     */
    void setRightClickDelay(int delay);

    /**
     * Accesses Minecraft's timer.
     *
     * @return minecraft's timer.
     */
    RenderTickCounter getTimer();

    /**
     * Invokes the 1.21.11 equivalents of the legacy click methods:
     * <ul>
     *     <li>{@code doItemUse()} for {@link Click#RIGHT}</li>
     *     <li>{@code doAttack()} for {@link Click#LEFT}</li>
     *     <li>{@code doItemPick()} for {@link Click#MIDDLE}</li>
     * </ul>
     *
     * @param type the type of click.
     */
    void click(Click type);

    /** @return the current gameloop, incremented once per {@code run()} iteration. */
    int getGameLoop();

    /** @return <tt>true</tt> if 3arthh4ck is running. */
    boolean isEarthhackRunning();

    /**
     * Drains the inherited {@code ThreadExecutor.tasks} queue via the public
     * {@code runTask()} pump, replacing the old {@code scheduledTasks} drain.
     */
    void runScheduledTasks();

    /** Mouse Button to click with. */
    enum Click
    {
        RIGHT,
        LEFT,
        MIDDLE
    }

}
