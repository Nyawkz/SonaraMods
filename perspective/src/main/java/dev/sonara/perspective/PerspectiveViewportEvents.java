package dev.sonara.perspective;

import dev.sonara.perspective.PerspectiveController.Preset;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid=PerspectiveMod.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class PerspectiveViewportEvents {
    private PerspectiveViewportEvents(){}
    @SubscribeEvent public static void onFov(ViewportEvent.ComputeFov event){
        Preset preset=PerspectiveController.current();
        if(preset!=null&&preset.customFov&&preset.fov>=40&&preset.fov<=110)event.setFOV(preset.fov);
    }
}
