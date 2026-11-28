package me.earth.earthhack.impl.event.events.movement;

import me.earth.earthhack.api.event.events.Event;
import me.earth.earthhack.impl.util.minecraft.MovementInput;

public class MovementInputEvent extends Event
{
    private final MovementInput input;
    private final boolean playerInput;

    public MovementInputEvent(MovementInput input)
    {
        this(input, true);
    }

    public MovementInputEvent(MovementInput input, boolean playerInput)
    {
        this.input = input;
        this.playerInput = playerInput;
    }

    public MovementInput getInput()
    {
        return input;
    }

    public boolean isPlayerInput()
    {
        return playerInput;
    }

}
