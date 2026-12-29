package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.service.ArcaneService;
import dev.sonara.arcanecombat.network.OpenBeltMenuPayload;
import dev.sonara.arcanecombat.state.ArcaneState;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public final class ArcaneNetwork {
    private ArcaneNetwork(){}
    public static void registerPayloads(RegisterPayloadHandlersEvent event){
        var registrar=event.registrar("1");
        registrar.playToServer(CastAbilityPayload.TYPE,CastAbilityPayload.STREAM_CODEC,ArcaneNetwork::handleCast);
        registrar.playToServer(OpenBeltMenuPayload.TYPE,OpenBeltMenuPayload.STREAM_CODEC,(payload,context)->{if(context.player() instanceof ServerPlayer player)ArcaneService.openBeltMenu(player);});
        registrar.playToServer(EquipRunePayload.TYPE,EquipRunePayload.STREAM_CODEC,ArcaneNetwork::handleEquipRune);
        registrar.playToServer(ToggleBeltPayload.TYPE,ToggleBeltPayload.STREAM_CODEC,ArcaneNetwork::handleToggleBelt);
        registrar.playToClient(AbilityStatePayload.TYPE,AbilityStatePayload.STREAM_CODEC,(payload,context)->ArcaneState.apply(payload));
    }
    private static void handleCast(CastAbilityPayload payload,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)ArcaneService.cast(player,payload.abilityIndex());
    }
    private static void handleEquipRune(EquipRunePayload payload,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)ArcaneService.equipRune(player,payload.slot(),payload.runeId());
    }
    private static void handleToggleBelt(ToggleBeltPayload payload,IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)ArcaneService.unequipBelt(player);
    }
}
