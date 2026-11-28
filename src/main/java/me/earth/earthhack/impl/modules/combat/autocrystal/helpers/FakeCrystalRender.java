package me.earth.earthhack.impl.modules.combat.autocrystal.helpers;

import me.earth.earthhack.api.setting.Setting;
import me.earth.earthhack.api.util.interfaces.Globals;
import me.earth.earthhack.impl.util.render.RenderAdapter;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FakeCrystalRender implements Globals
{
    private final List<EndCrystalEntity> crystals = new ArrayList<>();
    private final Setting<Integer> simulate;

    public FakeCrystalRender(Setting<Integer> simulate)
    {
        this.simulate = simulate;
    }

    public void addFakeCrystal(EndCrystalEntity crystal)
    {
        crystal.setShowBottom(false);
        mc.execute(() -> // TODO: why what?
        {
            if (mc.world != null)
            {
                for (EndCrystalEntity entity : mc.world.getEntitiesByType(
                                                net.minecraft.util.TypeFilter.instanceOf(EndCrystalEntity.class),
                                                 crystal.getBoundingBox(),
                                                 entity -> true))
                {
                    crystal.endCrystalAge = entity.endCrystalAge;
                    break;
                }
            }

            crystals.add(crystal);
        });
    }

    public void onSpawn(EndCrystalEntity crystal)
    {
        Iterator<EndCrystalEntity> itr = crystals.iterator();
        while (itr.hasNext())
        {
            EndCrystalEntity fake = itr.next();
            if (fake.getBoundingBox()
                    .intersects(crystal.getBoundingBox()))
            {
                crystal.endCrystalAge = fake.endCrystalAge;
                itr.remove();
            }
        }
    }

    public void tick()
    {
        if (simulate.getValue() == 0)
        {
            crystals.clear();
            return;
        }

        Iterator<EndCrystalEntity> itr = crystals.iterator();
        while (itr.hasNext())
        {
            EndCrystalEntity crystal = itr.next();
            crystal.tick();
            if (++crystal.age >= simulate.getValue())
            {
                crystal.discard();
                itr.remove();
            }
        }
    }

    public void render(float partialTicks)
    {
        if (RenderAdapter.worldContext() == null)
        {
            return;
        }

        EntityRenderManager manager = mc.getEntityRenderDispatcher();
        MatrixStack matrices = RenderAdapter.matrices();
        OrderedRenderCommandQueue queue = RenderAdapter.worldContext().commandQueue();
        CameraRenderState cameraState =
            RenderAdapter.worldContext().worldState().cameraRenderState;
        net.minecraft.util.math.Vec3d camera = RenderAdapter.camera().getCameraPos();
        for (EndCrystalEntity crystal : crystals)
        {
            EntityRenderState state = manager.getAndUpdateRenderState(crystal, partialTicks);
            manager.render(state, cameraState,
                crystal.getX() - camera.x,
                crystal.getY() - camera.y,
                crystal.getZ() - camera.z,
                matrices, queue);
        }
    }

    public void clear()
    {
        crystals.clear();
    }

}
