package me.earth.earthhack.impl.util.render.entity;

import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;

/**
 * A snapshot of a player model. The model no longer animates from the live
 * entity; the render-state fields are copied once in the constructor and are
 * reapplied for every render pass.
 */
public class StaticModelPlayer extends PlayerEntityModel implements Globals
{
    private final PlayerEntity player;
    private float limbSwing;
    private float limbSwingAmount;
    private float yaw;
    private float yawHead;
    private float pitch;
    private boolean armorLayersDisabled;

    public StaticModelPlayer(PlayerEntity playerIn,
                             boolean smallArms,
                             float modelSize)
    {
        super(TexturedModelData.of(
                PlayerEntityModel.getTexturedModelData(
                        new Dilation(modelSize), smallArms),
                64, 64).createModel(), smallArms);
        this.player = playerIn;
        this.limbSwing = player.limbAnimator.getAnimationProgress(0.0F);
        this.limbSwingAmount = player.limbAnimator.getAmplitude(0.0F);
        this.yaw = player.getYaw();
        this.yawHead = player.getHeadYaw();
        this.pitch = player.getPitch(0.0F);
        setAngles(createState(0.0F));
    }

    public void render(float scale)
    {
        setAngles(createState(RenderAdapter.partialTicks()));
        if (armorLayersDisabled)
        {
            applyArmorLayers();
        }

        MatrixStack matrices = RenderAdapter.matrices();
        matrices.push();
        matrices.scale(scale, scale, scale);
        super.render(matrices, RenderAdapter.filled(),
                LightmapTextureManager.pack(15, 15),
                OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    private PlayerEntityRenderState createState(float partialTicks)
    {
        PlayerEntityRenderState state = new PlayerEntityRenderState();
        state.sneaking = player.isSneaking();
        state.isInSneakingPose = player.isSneaking();
        state.bodyYaw = yaw;
        state.relativeHeadYaw = yawHead - yaw;
        state.pitch = pitch;
        state.age = player.age;
        state.limbSwingAnimationProgress = limbSwing;
        state.limbSwingAmplitude = limbSwingAmount;
        state.handSwingProgress = player.getHandSwingProgress(partialTicks);
        state.mainArm = player.getMainArm();
        state.itemUseTime = player.getItemUseTimeLeft();
        state.rightArmPose = getArmPose(player,
                player.getMainArm() == Arm.RIGHT
                        ? player.getMainHandStack()
                        : player.getOffHandStack());
        state.leftArmPose = getArmPose(player,
                player.getMainArm() == Arm.RIGHT
                        ? player.getOffHandStack()
                        : player.getMainHandStack());
        state.hatVisible = true;
        state.jacketVisible = false;
        state.leftPantsLegVisible = false;
        state.rightPantsLegVisible = false;
        state.leftSleeveVisible = false;
        state.rightSleeveVisible = false;
        return state;
    }

    public void disableArmorLayers()
    {
        armorLayersDisabled = true;
        applyArmorLayers();
    }

    private void applyArmorLayers()
    {
        jacket.hidden = true;
        leftPants.hidden = true;
        rightPants.hidden = true;
        leftSleeve.hidden = true;
        rightSleeve.hidden = true;
        hat.hidden = false;
        head.hidden = true;
    }

    public PlayerEntity getPlayer()
    {
        return player;
    }

    public float getLimbSwing()
    {
        return limbSwing;
    }

    public void setLimbSwing(float limbSwing)
    {
        this.limbSwing = limbSwing;
    }

    public float getLimbSwingAmount()
    {
        return limbSwingAmount;
    }

    public void setLimbSwingAmount(float limbSwingAmount)
    {
        this.limbSwingAmount = limbSwingAmount;
    }

    public float getYaw()
    {
        return yaw;
    }

    public void setYaw(float yaw)
    {
        this.yaw = yaw;
    }

    public float getYawHead()
    {
        return yawHead;
    }

    public void setYawHead(float yawHead)
    {
        this.yawHead = yawHead;
    }

    public float getPitch()
    {
        return pitch;
    }

    public void setPitch(float pitch)
    {
        this.pitch = pitch;
    }

    private static BipedEntityModel.ArmPose getArmPose(PlayerEntity player,
                                                       ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return BipedEntityModel.ArmPose.EMPTY;
        }
        if (stack.getItem() instanceof BowItem
                && player.getItemUseTimeLeft() > 0)
        {
            return BipedEntityModel.ArmPose.BOW_AND_ARROW;
        }
        return BipedEntityModel.ArmPose.ITEM;
    }

}
