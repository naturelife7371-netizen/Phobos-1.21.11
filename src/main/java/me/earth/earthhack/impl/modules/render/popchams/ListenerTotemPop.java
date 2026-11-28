package me.earth.earthhack.impl.modules.render.popchams;

import me.earth.earthhack.impl.event.events.misc.TotemPopEvent;
import me.earth.earthhack.impl.event.listeners.ModuleListener;
import me.earth.earthhack.impl.util.minecraft.PlayerUtil;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;

final class ListenerTotemPop extends ModuleListener<PopChams, TotemPopEvent> {
    public ListenerTotemPop(PopChams module) {
        super(module, TotemPopEvent.class);
    }

    @Override
    public void invoke(TotemPopEvent event) {
        if (!module.isValidEntity(event.getEntity()))
            return;
        PlayerEntity player = event.getEntity();

        module.getPopDataList().add(new PopChams.PopData(PlayerUtil.copyPlayer(event.getEntity(), module.copyAnimations.getValue()),
                        System.currentTimeMillis(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        player instanceof AbstractClientPlayerEntity && ((AbstractClientPlayerEntity)player).getSkin().model()
                            == net.minecraft.entity.player.PlayerSkinType.SLIM ));
    }
}
