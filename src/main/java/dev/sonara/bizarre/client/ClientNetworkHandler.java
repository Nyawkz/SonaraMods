package dev.sonara.bizarre.client;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.network.StandOwnershipPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
@EventBusSubscriber(modid=SonarasBizarreAdventure.MOD_ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ClientNetworkHandler {
 private ClientNetworkHandler(){}
 @SubscribeEvent public static void register(RegisterClientPayloadHandlersEvent event){event.register(StandOwnershipPayload.TYPE,(payload,context)->context.enqueueWork(()->ClientStandCache.set(payload.playerId(),payload.standId())));}
}
