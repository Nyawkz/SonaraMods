package dev.sonara.bizarre.network;
import dev.sonara.bizarre.data.PlayerStandData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public final class NetworkHandler {
    private NetworkHandler(){}
    public static void registerPayloads(RegisterPayloadHandlersEvent event){
        event.registrar("1").playToServer(ToggleStandPayload.TYPE,ToggleStandPayload.STREAM_CODEC,NetworkHandler::handleToggle);
    }
    private static void handleToggle(ToggleStandPayload payload,IPayloadContext context){
        context.enqueueWork(()->{
            if(context.player() instanceof ServerPlayer player && PlayerStandData.hasStand(player)){
                boolean summoned=PlayerStandData.toggleSummoned(player);
                player.displayClientMessage(Component.translatable(summoned?"message.sba.stand_summoned":"message.sba.stand_dismissed"),true);
            }
        });
    }
}
