package dev.sonara.bizarre.entity.behavior;
import dev.sonara.bizarre.entity.StandAnimation;
import dev.sonara.bizarre.entity.StandBehavior;
import dev.sonara.bizarre.entity.StandEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
public final class WhitesnakeBehavior implements StandBehavior {
 @Override public boolean tick(StandEntity stand,Player owner){
  int timestamp=owner.getLastHurtByMobTimestamp();
  if(timestamp!=stand.getLastOwnerHurtTimestamp()){
   stand.setLastOwnerHurtTimestamp(timestamp);
   LivingEntity attacker=owner.getLastHurtByMob();
   if(attacker!=null&&attacker.isAlive()&&attacker!=owner)stand.setAutonomousTarget(attacker);
  }
  LivingEntity target=stand.getAutonomousTarget();
  if(target==null)return false;
  if(!target.isAlive()||target.level()!=owner.level()||target.distanceToSqr(owner)>144.0){stand.setAutonomousTarget(null);return false;}
  Vec3 direction=target.position().subtract(owner.position()).normalize();
  Vec3 goal=target.position().subtract(direction.scale(1.25)).add(0,0.2,0);
  Vec3 next=stand.position().lerp(goal,0.22);stand.setPos(next.x,next.y,next.z);
  double dx=target.getX()-stand.getX(),dz=target.getZ()-stand.getZ();
  stand.setYRot((float)Math.toDegrees(Math.atan2(-dx,dz)));
  if(stand.distanceToSqr(target)<4.0&&stand.tickCount>=stand.getAutonomousAttackReadyTick()){
   target.hurt(owner.damageSources().playerAttack(owner),3.0f);
   target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,30,0));
   stand.playAnimation(StandAnimation.PUNCH);stand.setAutonomousAttackReadyTick(stand.tickCount+28);
  }
  return true;
 }
}
