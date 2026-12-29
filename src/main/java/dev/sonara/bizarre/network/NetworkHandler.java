package dev.sonara.bizarre.network;
import dev.sonara.bizarre.service.StandSummonService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public final class NetworkHandler {
 private NetworkHandler(){}
 public static void registerPayloads(RegisterPayloadHandlersEvent event){event.registrar("1").playToServer(ToggleStandPayload.TYPE,ToggleStandPayload.STREAM_CODEC,NetworkHandler::handleToggle).playToClient(StandOwnershipPayload.TYPE,StandOwnershipPayload.STREAM_CODEC,(payload,context)->{});}
 private static void handleToggle(ToggleStandPayload payload,IPayloadContext context){context.enqueueWork(()->{if(context.player() instanceof ServerPlayer player)StandSummonService.toggle(player);});}
}
