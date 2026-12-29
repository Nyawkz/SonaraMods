package dev.sonara.bizarre.entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import java.util.UUID;
public final class StandEntity extends ArmorStand {
 private static final EntityDataAccessor<Optional<UUID>> OWNER=SynchedEntityData.defineId(StandEntity.class,EntityDataSerializers.OPTIONAL_UUID);
 private static final EntityDataAccessor<String> STAND_ID=SynchedEntityData.defineId(StandEntity.class,EntityDataSerializers.STRING);
 private static final EntityDataAccessor<Integer> ANIMATION=SynchedEntityData.defineId(StandEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> ANIMATION_START=SynchedEntityData.defineId(StandEntity.class,EntityDataSerializers.INT);
 private int dismissTicks=0,lastOwnerHurtTimestamp=-1,autonomousAttackReadyTick=0;
 private LivingEntity autonomousTarget;
 public StandEntity(EntityType<? extends ArmorStand> type,Level level){
  super(type,level);setInvisible(false);setNoGravity(true);setNoBasePlate(true);setShowArms(true);setInvulnerable(true);setSilent(true);setCustomNameVisible(false);
 }
 @Override protected void defineSynchedData(SynchedEntityData.Builder builder){
  super.defineSynchedData(builder);builder.define(OWNER,Optional.empty());builder.define(STAND_ID,"star_platinum");builder.define(ANIMATION,StandAnimation.IDLE.ordinal());builder.define(ANIMATION_START,0);
 }
 public void setOwner(Player owner){entityData.set(OWNER,Optional.of(owner.getUUID()));lastOwnerHurtTimestamp=owner.getLastHurtByMobTimestamp();}
 public boolean isOwnedBy(Player player){return entityData.get(OWNER).filter(player.getUUID()::equals).isPresent();}
 public Optional<UUID> getOwnerId(){return entityData.get(OWNER);}
 public String getStandId(){return entityData.get(STAND_ID);}
 public void setStandId(String id){entityData.set(STAND_ID,id);}
 public void playAnimation(StandAnimation animation){entityData.set(ANIMATION,animation.ordinal());entityData.set(ANIMATION_START,tickCount);}
 public StandAnimation getAnimation(){return StandAnimation.fromId(entityData.get(ANIMATION));}
 public int getAnimationElapsed(){return Math.max(0,tickCount-entityData.get(ANIMATION_START));}
 public void beginDismiss(){playAnimation(StandAnimation.DISMISS);dismissTicks=StandAnimation.DISMISS.duration();autonomousTarget=null;}
 public int getLastOwnerHurtTimestamp(){return lastOwnerHurtTimestamp;}
 public void setLastOwnerHurtTimestamp(int timestamp){lastOwnerHurtTimestamp=timestamp;}
 public LivingEntity getAutonomousTarget(){return autonomousTarget;}
 public void setAutonomousTarget(LivingEntity target){autonomousTarget=target;}
 public int getAutonomousAttackReadyTick(){return autonomousAttackReadyTick;}
 public void setAutonomousAttackReadyTick(int tick){autonomousAttackReadyTick=tick;}
 @Override public void tick(){
  super.tick();if(level().isClientSide)return;
  if(dismissTicks>0){if(--dismissTicks<=0)discard();return;}
  Optional<UUID> ownerId=entityData.get(OWNER);if(ownerId.isEmpty()){discard();return;}
  Player owner=level().getPlayerByUUID(ownerId.get());if(owner==null||!owner.isAlive()){discard();return;}
  if(getAnimation()!=StandAnimation.IDLE&&getAnimationElapsed()>=getAnimation().duration())playAnimation(StandAnimation.IDLE);
  if(StandBehaviorController.tick(this,owner))return;
  Vec3 look=owner.getLookAngle();Vec3 target=owner.position().subtract(look.x*1.05,0,look.z*1.05).add(0,0.62,0);
  Vec3 smoothed=position().lerp(target,0.32);setPos(smoothed.x,smoothed.y,smoothed.z);setYRot(owner.getYRot());setXRot(owner.getXRot()*0.12f);
 }
 @Override public boolean isPushable(){return false;}
 @Override public boolean isPickable(){return false;}
 @Override public void addAdditionalSaveData(CompoundTag tag){
  super.addAdditionalSaveData(tag);entityData.get(OWNER).ifPresent(id->tag.putUUID("SBAOwner",id));tag.putString("SBAStand",getStandId());tag.putInt("SBAAnimation",entityData.get(ANIMATION));
 }
 @Override public void readAdditionalSaveData(CompoundTag tag){
  super.readAdditionalSaveData(tag);if(tag.hasUUID("SBAOwner"))entityData.set(OWNER,Optional.of(tag.getUUID("SBAOwner")));setStandId(tag.getString("SBAStand"));entityData.set(ANIMATION,tag.getInt("SBAAnimation"));
 }
}
