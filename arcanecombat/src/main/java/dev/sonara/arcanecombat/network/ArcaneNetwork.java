package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.service.ArcaneService;
import dev.sonara.arcanecombat.state.ArcaneState;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public final class ArcaneNetwork {
 private ArcaneNetwork(){}
 public static void registerPayloads(RegisterPayloadHandlersEvent event){
  var r=event.registrar("1");
  r.playToServer(CastAbilityPayload.TYPE,CastAbilityPayload.STREAM_CODEC,ArcaneNetwork::handleCast);
  r.playToServer(OpenBeltMenuPayload.TYPE,OpenBeltMenuPayload.STREAM_CODEC,(p,c)->{if(c.player() instanceof ServerPlayer sp)ArcaneService.openBeltMenu(sp);});
  r.playToServer(ToggleSpellModePayload.TYPE,ToggleSpellModePayload.STREAM_CODEC,(p,c)->{if(c.player() instanceof ServerPlayer sp)ArcaneService.setSpellMode(sp,p.enabled());});
  r.playToServer(EquipRunePayload.TYPE,EquipRunePayload.STREAM_CODEC,ArcaneNetwork::handleEquipRune);
  r.playToServer(ToggleBeltPayload.TYPE,ToggleBeltPayload.STREAM_CODEC,ArcaneNetwork::handleToggleBelt);
  r.playToClient(AbilityStatePayload.TYPE,AbilityStatePayload.STREAM_CODEC,(p,c)->ArcaneState.apply(p));
 }
 private static void handleCast(CastAbilityPayload p,IPayloadContext c){if(c.player() instanceof ServerPlayer sp)ArcaneService.cast(sp,p.abilityIndex());}
 private static void handleEquipRune(EquipRunePayload p,IPayloadContext c){if(c.player() instanceof ServerPlayer sp)ArcaneService.equipRune(sp,p.slot(),p.runeId());}
 private static void handleToggleBelt(ToggleBeltPayload p,IPayloadContext c){if(c.player() instanceof ServerPlayer sp)ArcaneService.unequipBelt(sp);}
}