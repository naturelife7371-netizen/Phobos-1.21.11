package me.earth.earthhack.impl.util.minecraft;

/**
 * 1.21.11 replacement for the mutable 1.12.2 MovementInput. Vanilla's
 * MovementInput is now an immutable record, so the archived movement helpers
 * keep their original fields through this class.
 */
public class MovementInput {
    public float moveForward;
    public float moveStrafe;
    public boolean forwardKeyDown;
    public boolean backKeyDown;
    public boolean leftKeyDown;
    public boolean rightKeyDown;
    public boolean jump;
    public boolean sneak;
    public boolean sprint;
}
