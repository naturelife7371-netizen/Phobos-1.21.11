package me.earth.earthhack.impl.core.ducks.entity.living;

public interface IEntityWolf
{
    /** Legacy isWet field is now WolfEntity.furWet. */
    boolean getIsWet();

    void setIsWet(boolean wet);
}
