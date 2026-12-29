package dev.sonara.bizarre.client;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.client.model.StandModel;
import dev.sonara.bizarre.client.renderer.StandRenderer;
import dev.sonara.bizarre.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
@EventBusSubscriber(modid=SonarasBizarreAdventure.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class StandRenderEvents {
 private StandRenderEvents(){}
 @SubscribeEvent public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event){event.registerLayerDefinition(ModModelLayers.STAND,StandModel::createLayer);}
 @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event){event.registerEntityRenderer(ModEntities.STAND.get(),StandRenderer::new);}
}
