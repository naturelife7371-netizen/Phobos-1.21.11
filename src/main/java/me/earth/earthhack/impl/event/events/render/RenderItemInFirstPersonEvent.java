package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.event.events.StageEvent;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class RenderItemInFirstPersonEvent extends StageEvent
{

    /*private final ItemRenderer renderItem;
    private final ItemStack stack;
    private final LivingEntity entity;
    private final ItemDisplayContext transformType;
    private final boolean leftHanded;*/

    private final LivingEntity entity;
    private ItemStack stack;
    private ItemDisplayContext transformType;
    private final boolean leftHanded;

    /*public RenderItemInFirstPersonEvent(ItemRenderer renderItem, ItemStack stack, LivingEntity entity, ItemDisplayContext transformType, boolean leftHanded, Stage stage)
    {
        super(stage);
        this.renderItem = renderItem;
        this.stack = stack;
        this.entity = entity;
        this.transformType = transformType;
        this.leftHanded = leftHanded;
    }*/

    public RenderItemInFirstPersonEvent(LivingEntity entitylivingbaseIn, ItemStack heldStack, ItemDisplayContext transform, boolean leftHanded, Stage stage) {
        super(stage);
        this.entity = entitylivingbaseIn;
        this.stack = heldStack;
        this.transformType = transform;
        this.leftHanded = leftHanded;
    }

    public ItemDisplayContext getTransformType() {
        return transformType;
    }

    public void setTransformType(ItemDisplayContext transformType) {
        this.transformType = transformType;
    }

    public boolean isLeftHanded() {
        return leftHanded;
    }

    public ItemStack getStack() {
        return stack;
    }

    public void setStack(ItemStack stack) {
        this.stack = stack;
    }

    public LivingEntity getEntity() {
        return entity;
    }

}