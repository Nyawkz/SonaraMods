package dev.sonara.bizarre.network;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.data.PlayerStandData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid=SonarasBizarreAdventure.MOD_ID)
public final class StandVisibilityEvents {
 private StandVisibilityEvents(){}
 @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent event){
  if(!(event.getEntity() instanceof ServerPlayer joining))return;
  PlayerStandData.setSummoned(joining,false);
  for(ServerPlayer online:joining.getServer().getPlayerList().getPlayers())PacketDistributor.sendToPlayer(joining,new StandOwnershipPayload(online.getUUID().toString(),PlayerStandData.getStand(online)));
  PacketDistributor.sendToAllPlayers(new StandOwnershipPayload(joining.getUUID().toString(),PlayerStandData.getStand(joining)));
 }
 @SubscribeEvent public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event){
  if(event.getEntity() instanceof ServerPlayer player){PlayerStandData.setSummoned(player,false);PacketDistributor.sendToAllPlayers(new StandOwnershipPayload(player.getUUID().toString(),""));}
 }
 @SubscribeEvent public static void onRespawn(PlayerEvent.PlayerRespawnEvent event){if(event.getEntity() instanceof ServerPlayer player)PlayerStandData.setSummoned(player,false);}
 @SubscribeEvent public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event){if(event.getEntity() instanceof ServerPlayer player)PlayerStandData.setSummoned(player,false);}
}
