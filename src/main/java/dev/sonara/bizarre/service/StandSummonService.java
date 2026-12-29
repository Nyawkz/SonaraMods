package dev.sonara.bizarre.service;
import dev.sonara.bizarre.data.PlayerStandData;
import dev.sonara.bizarre.entity.StandAnimation;
import dev.sonara.bizarre.entity.StandEntity;
import dev.sonara.bizarre.network.StandOwnershipPayload;
import dev.sonara.bizarre.registry.ModEntities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
public final class StandSummonService {
 private StandSummonService(){}
 public static void install(Player player,String standId){
  dismiss(player);if(standId==null)PlayerStandData.clear(player);else PlayerStandData.setStand(player,standId);
  if(player instanceof ServerPlayer)PacketDistributor.sendToAllPlayers(new StandOwnershipPayload(player.getUUID().toString(),PlayerStandData.getStand(player)));
 }
 public static void toggle(ServerPlayer player){
  if(!PlayerStandData.hasStand(player))return;
  boolean summoned=PlayerStandData.toggleSummoned(player);
  if(summoned)summon(player);else dismiss(player);
 }
 private static void summon(ServerPlayer player){
  StandEntity stand=new StandEntity(ModEntities.STAND.get(),player.level());stand.setOwner(player);stand.setStandId(PlayerStandData.getStand(player));
  Vec3 look=player.getLookAngle();Vec3 pos=player.position().subtract(look.x*1.05,0,look.z*1.05).add(0,0.62,0);
  stand.moveTo(pos.x,pos.y,pos.z,player.getYRot(),0);stand.playAnimation(StandAnimation.SUMMON);player.level().addFreshEntity(stand);
 }
 public static void dismiss(Player player){
  for(StandEntity stand:player.level().getEntitiesOfClass(StandEntity.class,player.getBoundingBox().inflate(128),e->e.isOwnedBy(player)))stand.beginDismiss();
 }
 public static StandEntity findSummoned(Player player){
  return player.level().getEntitiesOfClass(StandEntity.class,player.getBoundingBox().inflate(128),e->e.isOwnedBy(player)).stream().findFirst().orElse(null);
 }
}
