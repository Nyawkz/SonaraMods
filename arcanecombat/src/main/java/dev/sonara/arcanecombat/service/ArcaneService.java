package dev.sonara.arcanecombat.service;
import dev.sonara.arcanecombat.network.AbilityStatePayload;
import dev.sonara.arcanecombat.registry.ArcaneItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.Comparator;
import java.util.List;

public final class ArcaneService {
 private static final String ROOT="arcanecombat",BELT="belt",COOLDOWN="cooldownUntil",SPELL_MODE="spellMode",SAVED_HOTBAR="savedHotbar";
 private ArcaneService(){}
 private static CompoundTag data(ServerPlayer p){CompoundTag root=p.getPersistentData();if(!root.contains(ROOT,Tag.TAG_COMPOUND))root.put(ROOT,new CompoundTag());return root.getCompound(ROOT);}
 public static void sync(ServerPlayer p){CompoundTag t=data(p);PacketDistributor.sendToPlayer(p,new AbilityStatePayload(t.getBoolean(BELT),t.getString("rune0"),t.getString("rune1"),t.getString("rune2"),t.getBoolean(SPELL_MODE)));}
 public static void equipBelt(ServerPlayer p,InteractionHand hand){CompoundTag t=data(p);if(t.getBoolean(BELT)){p.displayClientMessage(Component.translatable("message.arcanecombat.belt_already_equipped"),true);return;}ItemStack held=p.getItemInHand(hand);if(!held.is(ArcaneItems.RUNE_BELT.get()))return;held.shrink(1);t.putBoolean(BELT,true);p.displayClientMessage(Component.translatable("message.arcanecombat.belt_equipped"),true);sync(p);}
 public static void unequipBelt(ServerPlayer p){CompoundTag t=data(p);if(!t.getBoolean(BELT))return;if(t.getBoolean(SPELL_MODE))setSpellMode(p,false);t.putBoolean(BELT,false);ItemStack belt=new ItemStack(ArcaneItems.RUNE_BELT.get());if(!p.getInventory().add(belt))p.drop(belt,false);p.displayClientMessage(Component.translatable("message.arcanecombat.belt_unequipped"),true);sync(p);}
 public static void setSpellMode(ServerPlayer p,boolean enabled){
  CompoundTag t=data(p);
  if(enabled&&!t.getBoolean(BELT)){p.displayClientMessage(Component.translatable("message.arcanecombat.need_belt"),true);sync(p);return;}
  if(t.getBoolean(SPELL_MODE)==enabled){if(enabled)applySpellHotbar(p,t);sync(p);return;}
  if(enabled){ListTag saved=new ListTag();for(int i=0;i<9;i++)saved.add(p.getInventory().getItem(i).save(p.registryAccess()));t.put(SAVED_HOTBAR,saved);t.putBoolean(SPELL_MODE,true);applySpellHotbar(p,t);}
  else{restoreHotbar(p,t);t.putBoolean(SPELL_MODE,false);}
  p.getInventory().setChanged();sync(p);
 }
 private static void applySpellHotbar(ServerPlayer p,CompoundTag t){
  for(int slot=0;slot<9;slot++){
   String rune=t.getString("rune"+(slot/3));int ability=slot%3+1;
   int model=switch(rune){case "ember"->ability;case "frost"->ability+3;case "gale"->ability+6;default->0;};
   String id=rune.isBlank()?"empty":rune+"_"+ability;
   ItemStack stack=new ItemStack(ArcaneItems.SPELL_ITEM.get());
   stack.set(DataComponents.CUSTOM_MODEL_DATA,new CustomModelData(model));
   stack.set(DataComponents.CUSTOM_NAME,Component.translatable("spell.arcanecombat."+id));
   p.getInventory().setItem(slot,stack);
  }
  p.getInventory().setChanged();
 }
 private static void restoreHotbar(ServerPlayer p,CompoundTag t){
  if(t.contains(SAVED_HOTBAR,Tag.TAG_LIST)){ListTag saved=t.getList(SAVED_HOTBAR,Tag.TAG_COMPOUND);for(int i=0;i<Math.min(9,saved.size());i++)p.getInventory().setItem(i,ItemStack.parseOptional(p.registryAccess(),saved.getCompound(i)));}
  t.remove(SAVED_HOTBAR);p.getInventory().setChanged();
 }
 public static void equipRune(ServerPlayer p,int slot,String runeId){
  if(slot<0||slot>2||!List.of("ember","frost","gale").contains(runeId))return;CompoundTag t=data(p);if(!t.getBoolean(BELT))return;
  Item item=ArcaneItems.runeItem(runeId);if(item==null)return;String old=t.getString("rune"+slot);if(old.equals(runeId))return;
  int found=-1;for(int i=0;i<p.getInventory().items.size();i++)if(p.getInventory().items.get(i).is(item)){found=i;break;}
  if(found<0){p.displayClientMessage(Component.translatable("message.arcanecombat.rune_missing"),true);return;}
  p.getInventory().items.get(found).shrink(1);
  if(!old.isBlank()){Item previous=ArcaneItems.runeItem(old);if(previous!=null){ItemStack returned=new ItemStack(previous);if(!p.getInventory().add(returned))p.drop(returned,false);}}
  t.putString("rune"+slot,runeId);if(t.getBoolean(SPELL_MODE))applySpellHotbar(p,t);
  p.displayClientMessage(Component.translatable("message.arcanecombat.rune_equipped",Component.translatable("item.arcanecombat."+runeId+"_rune")),true);sync(p);
 }
 public static void openBeltMenu(ServerPlayer p){if(!data(p).getBoolean(BELT)){p.displayClientMessage(Component.translatable("message.arcanecombat.need_belt"),true);return;}p.openMenu(new SimpleMenuProvider((id,inv,owner)->new dev.sonara.arcanecombat.client.RuneBeltMenu(id,inv,owner),Component.translatable("screen.arcanecombat.title")));}
 public static void cast(ServerPlayer p,int index){
  if(index<0||index>8)return;CompoundTag t=data(p);if(!t.getBoolean(BELT)||!t.getBoolean(SPELL_MODE))return;String rune=t.getString("rune"+(index/3));if(rune.isBlank())return;
  long now=p.level().getGameTime();if(now<t.getLong(COOLDOWN))return;t.putLong(COOLDOWN,now+10);
  switch(rune){case "ember"->castEmber(p,index%3);case "frost"->castFrost(p,index%3);case "gale"->castGale(p,index%3);}
 }
 private static LivingEntity target(ServerPlayer p,double range){Vec3 eye=p.getEyePosition(),look=p.getLookAngle();return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(range),e->e!=p&&e.isAlive()&&!e.isSpectator()).stream().filter(e->{Vec3 d=e.getEyePosition().subtract(eye);return d.lengthSqr()<=range*range&&look.dot(d.normalize())>0.88;}).min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);}
 private static List<LivingEntity> nearby(ServerPlayer p,double radius){return p.level().getEntitiesOfClass(LivingEntity.class,p.getBoundingBox().inflate(radius),e->e!=p&&e.isAlive()&&!e.isSpectator());}
 private static void fx(ServerPlayer p,ParticleOptions type,Vec3 pos,int count,double spread,double speed){p.serverLevel().sendParticles(type,pos.x,pos.y,pos.z,count,spread,spread,spread,speed);}
 private static void castEmber(ServerPlayer p,int a){
  ServerLevel level=p.serverLevel();
  if(a==0){Vec3 d=p.getLookAngle();SmallFireball f=new SmallFireball(level,p,d);f.setPos(p.getX()+d.x*.8,p.getEyeY()-.15+d.y*.8,p.getZ()+d.z*.8);level.addFreshEntity(f);Vec3 muzzle=p.getEyePosition().add(d.scale(.7));fx(p,ParticleTypes.FLAME,muzzle,22,.16,.035);fx(p,ParticleTypes.SOUL_FIRE_FLAME,muzzle,8,.10,.018);fx(p,ParticleTypes.LAVA,muzzle,2,.04,.01);}
  else if(a==1){Vec3 c=p.position();for(int i=0;i<28;i++){double q=Math.PI*2*i/28;Vec3 v=c.add(Math.cos(q)*4,.3,Math.sin(q)*4);fx(p,ParticleTypes.FLAME,v,4,.12,.02);fx(p,ParticleTypes.SOUL_FIRE_FLAME,v,2,.08,.012);}for(LivingEntity e:nearby(p,4.5)){e.hurt(p.damageSources().magic(),5);e.setRemainingFireTicks(60);fx(p,ParticleTypes.FLAME,e.position().add(0,e.getBbHeight()*.5,0),20,.35,.04);}}
  else{p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,200,0));p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,100,1));Vec3 center=p.position().add(0,1,0);fx(p,ParticleTypes.SOUL_FIRE_FLAME,center,40,.65,.045);fx(p,ParticleTypes.FLAME,center,28,.5,.04);fx(p,ParticleTypes.ENCHANT,center,36,.7,.5);for(int i=0;i<16;i++){double q=Math.PI*2*i/16;fx(p,ParticleTypes.SOUL_FIRE_FLAME,p.position().add(Math.cos(q)*1.25,.25,Math.sin(q)*1.25),2,.04,.01);}}
 }
 private static void castFrost(ServerPlayer p,int a){
  if(a==0){Vec3 d=p.getLookAngle();Snowball s=new Snowball(p.serverLevel(),p);s.setItem(new ItemStack(Items.SNOWBALL));s.setPos(p.getX()+d.x*.8,p.getEyeY()-.15+d.y*.8,p.getZ()+d.z*.8);s.setDeltaMovement(d.scale(1.7));p.serverLevel().addFreshEntity(s);LivingEntity e=target(p,18);if(e!=null){e.hurt(p.damageSources().magic(),4);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,2));fx(p,ParticleTypes.SNOWFLAKE,e.position().add(0,e.getBbHeight()*.5,0),32,.45,.025);}for(int i=1;i<=14;i++){Vec3 trail=p.getEyePosition().add(d.scale(i*.72));fx(p,ParticleTypes.SNOWFLAKE,trail,5,.09,.008);if(i%3==0)fx(p,ParticleTypes.END_ROD,trail,1,.025,.005);}}
  else if(a==1){LivingEntity e=target(p,16);if(e!=null){e.hurt(p.damageSources().magic(),2);e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,180,5));e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,1));Vec3 c=e.position().add(0,e.getBbHeight()*.5,0);fx(p,ParticleTypes.SNOWFLAKE,c,72,.72,.045);fx(p,ParticleTypes.POOF,c,24,.45,.025);fx(p,ParticleTypes.END_ROD,c,14,.32,.018);}}
  else{p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,120,0));p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0));Vec3 center=p.position().add(0,1,0);fx(p,ParticleTypes.SNOWFLAKE,center,56,.75,.03);fx(p,ParticleTypes.END_ROD,center,18,.55,.02);fx(p,ParticleTypes.ENCHANT,center,28,.65,.35);}
 }
 private static void castGale(ServerPlayer p,int a){
  if(a==0){Vec3 start=p.position().add(0,.8,0),d=p.getLookAngle();p.setDeltaMovement(d.scale(1.35).add(0,.22,0));p.hasImpulse=true;p.fallDistance=0;for(int i=0;i<12;i++){Vec3 trail=start.add(d.scale(-i*.38));fx(p,ParticleTypes.CLOUD,trail,6,.16,.02);if(i%2==0)fx(p,ParticleTypes.ELECTRIC_SPARK,trail,2,.08,.025);}fx(p,ParticleTypes.SWEEP_ATTACK,start,4,.18,0);}
  else if(a==1){LivingEntity e=target(p,18);if(e!=null){e.hurt(p.damageSources().magic(),5);e.knockback(1.4,p.getX()-e.getX(),p.getZ()-e.getZ());Vec3 c=e.position().add(0,e.getBbHeight()*.5,0);fx(p,ParticleTypes.CLOUD,c,42,.5,.05);fx(p,ParticleTypes.CRIT,c,24,.35,.05);fx(p,ParticleTypes.ELECTRIC_SPARK,c,18,.3,.035);}}
  else{Vec3 c=p.position().add(0,.25,0);for(int i=0;i<32;i++){double q=Math.PI*2*i/32;Vec3 point=c.add(Math.cos(q)*5,.15,Math.sin(q)*5);fx(p,ParticleTypes.CLOUD,point,4,.12,.025);fx(p,ParticleTypes.ELECTRIC_SPARK,point,2,.08,.025);}for(LivingEntity e:nearby(p,5)){e.hurt(p.damageSources().magic(),3);e.knockback(1.8,p.getX()-e.getX(),p.getZ()-e.getZ());}p.addEffect(new MobEffectInstance(MobEffects.JUMP,100,1));fx(p,ParticleTypes.POOF,c,44,.85,.045);fx(p,ParticleTypes.ELECTRIC_SPARK,c,28,.7,.04);fx(p,ParticleTypes.SWEEP_ATTACK,c,6,.45,.01);}
 }
 public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent e){if(e.getEntity() instanceof ServerPlayer p){CompoundTag t=data(p);if(t.getBoolean(SPELL_MODE))applySpellHotbar(p,t);sync(p);}}
 public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p){CompoundTag t=data(p);if(t.getBoolean(SPELL_MODE))applySpellHotbar(p,t);sync(p);}}
 public static void onPlayerClone(PlayerEvent.Clone e){CompoundTag old=e.getOriginal().getPersistentData();if(old.contains(ROOT,Tag.TAG_COMPOUND))e.getEntity().getPersistentData().put(ROOT,old.getCompound(ROOT).copy());}
}