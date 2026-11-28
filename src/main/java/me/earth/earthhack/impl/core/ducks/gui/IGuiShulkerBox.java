package me.earth.earthhack.impl.core.ducks.gui;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;

public interface IGuiShulkerBox {

    Inventory getInventory();

    PlayerInventory getPlayerInventory();

}
