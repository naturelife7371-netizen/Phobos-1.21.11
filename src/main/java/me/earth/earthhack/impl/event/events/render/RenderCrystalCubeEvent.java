package me.earth.earthhack.impl.event.events.render;

import me.earth.earthhack.api.event.events.Stage;
import me.earth.earthhack.api.event.events.StageEvent;
import net.minecraft.client.model.ModelPart;

public class RenderCrystalCubeEvent extends StageEvent
{

	private float scale;
	private ModelPart model;
	private final Model modelType;

	public RenderCrystalCubeEvent(float scale, ModelPart model, Model modelType, Stage stage)
	{
		super(stage);
		this.scale = scale;
		this.modelType = modelType;
		this.model = model;
	}

	public float getScale()
	{
		return scale;
	}

	public void setScale(float scale)
	{
		this.scale = scale;
	}

	public Model getModelType()
	{
		return modelType;
	}

	public ModelPart getModel()
	{
		return model;
	}

	public void setModel(ModelPart model)
	{
		this.model = model;
	}

	public enum Model
	{
		GLASS_1,
		GLASS_2,
		CUBE,
		BASE,
	}

}
