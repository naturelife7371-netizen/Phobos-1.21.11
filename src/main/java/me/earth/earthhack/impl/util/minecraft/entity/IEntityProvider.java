package me.earth.earthhack.impl.util.minecraft.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

import java.util.List;

public interface IEntityProvider
{
    List<Entity> getEntities();

    List<PlayerEntity> getPlayers();

}
