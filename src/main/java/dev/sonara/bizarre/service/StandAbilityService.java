package dev.sonara.bizarre.service;
import dev.sonara.bizarre.data.PlayerStandData;
import dev.sonara.bizarre.entity.StandAnimation;
import dev.sonara.bizarre.entity.StandEntity;
import dev.sonara.bizarre.registry.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.Comparator;
import java.util.List;
public final class StandAbilityService {
 private StandAbilityService(){}
 public static void use(ServerPlayer player){
  if(!PlayerStandData.hasStand(player)||!PlayerStandData.isSummoned(player))return;
  long now=player.level().getGameTime();if(now<PlayerStandData.abilityReadyAt(player)){player.displayClientMessage(Component.translatable("message.sba.ability_cooldown"),true);return;}
  PlayerStandData.setAbilityReadyAt(player,now+45);
  StandEntity stand=StandSummonService.findSummoned(player);if(stand==null)return;
  switch(PlayerStandData.getStand(player)){
   case "star_platinum"->starPlatinum(player,stand);
   case "the_world"->theWorld(player,stand);
   case "whitesnake"->whitesnake(player,stand);
   case "c_moon"->cMoon(player,stand);
   case "hierophant_green"->hierophantGreen(player,stand);
   default->{}
  }
 }
 private static List<LivingEntity> cone(ServerPlayer player,double range,double dot){
  Vec3 eye=player.getEyePosition(),direction=player.getLookAngle().normalize();
  return player.level().getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(range),target->{
   if(target==player||!target.isAlive())return false;
   Vec3 offset=target.position().add(0,target.getBbHeight()*0.5,0).subtract(eye);
   return offset.lengthSqr()<=range*range&&offset.normalize().dot(direction)>=dot;
  });
 }
 private static List<LivingEntity> radius(ServerPlayer player,double range){
  return player.level().getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(range),target->target!=player&&target.isAlive()&&target.distanceToSqr(player)<=range*range);
 }
 private static void starPlatinum(ServerPlayer player,StandEntity stand){
  stand.playAnimation(StandAnimation.BARRAGE);
  List<LivingEntity> targets=cone(player,5.0,0.28);
  for(LivingEntity target:targets){target.hurt(player.damageSources().playerAttack(player),7.0f);target.knockback(0.55,player.getX()-target.getX(),player.getZ()-target.getZ());}
  player.displayClientMessage(Component.translatable("ability.sba.star_platinum"),true);
 }
 private static void theWorld(ServerPlayer player,StandEntity stand){
  stand.playAnimation(StandAnimation.ABILITY);
  for(LivingEntity target:radius(player,7.0)){target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,65,8));target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,65,3));}
  player.displayClientMessage(Component.translatable("ability.sba.the_world"),true);
 }
 private static void whitesnake(ServerPlayer player,StandEntity stand){
  stand.playAnimation(StandAnimation.ABILITY);
  LivingEntity target=cone(player,5.0,0.25).stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
  if(target instanceof ServerPlayer victim&&PlayerStandData.hasStand(victim)){
   String extracted=PlayerStandData.getStand(victim);StandSummonService.install(victim,null);
   ItemEntity disk=new ItemEntity(player.level(),victim.getX(),victim.getY()+0.5,victim.getZ(),ModItems.diskStackFor(extracted));
   if(!disk.getItem().isEmpty())player.level().addFreshEntity(disk);
   victim.displayClientMessage(Component.translatable("message.sba.disc_extracted"),true);
  }else if(target!=null){
   target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,100,1));
   target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,60,1));
  }
  player.displayClientMessage(Component.translatable("ability.sba.whitesnake"),true);
 }
 private static void cMoon(ServerPlayer player,StandEntity stand){
  stand.playAnimation(StandAnimation.ABILITY);
  for(LivingEntity target:radius(player,6.0)){target.addEffect(new MobEffectInstance(MobEffects.LEVITATION,38,0));target.hurt(player.damageSources().playerAttack(player),2.0f);}
  player.displayClientMessage(Component.translatable("ability.sba.c_moon"),true);
 }
 private static void hierophantGreen(ServerPlayer player,StandEntity stand){
  stand.playAnimation(StandAnimation.HEAVY);
  for(LivingEntity target:cone(player,13.0,0.48)){
   target.hurt(player.damageSources().playerAttack(player),4.5f);
   target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,70,1));
   if(player.level() instanceof net.minecraft.server.level.ServerLevel server)server.sendParticles(ParticleTypes.CRIT,target.getX(),target.getY()+target.getBbHeight()*0.5,target.getZ(),8,0.25,0.25,0.25,0.02);
  }
  player.displayClientMessage(Component.translatable("ability.sba.hierophant_green"),true);
 }
}
