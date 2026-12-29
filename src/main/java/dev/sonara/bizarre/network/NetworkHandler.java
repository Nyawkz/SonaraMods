package dev.sonara.bizarre.network;
import dev.sonara.bizarre.data.StandVisibilityCache;
import dev.sonara.bizarre.service.StandAbilityService;
import dev.sonara.bizarre.service.StandSummonService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public final class NetworkHandler {
 private NetworkHandler(){}
 public static void registerPayloads(RegisterPayloadHandlersEvent event){
  event.registrar("1")
   .playToServer(ToggleStandPayload.TYPE,ToggleStandPayload.STREAM_CODEC,NetworkHandler::handleToggle)
   .playToServer(UseStandAbilityPayload.TYPE,UseStandAbilityPayload.STREAM_CODEC,NetworkHandler::handleAbility)
   .playToClient(StandOwnershipPayload.TYPE,StandOwnershipPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->StandVisibilityCache.set(payload.playerId(),payload.standId())));
 }
 private static void handleToggle(ToggleStandPayload payload,IPayloadContext context){context.enqueueWork(()->{if(context.player() instanceof ServerPlayer player)StandSummonService.toggle(player);});}
 private static void handleAbility(UseStandAbilityPayload payload,IPayloadContext context){context.enqueueWork(()->{if(context.player() instanceof ServerPlayer player)StandAbilityService.use(player);});}
}
