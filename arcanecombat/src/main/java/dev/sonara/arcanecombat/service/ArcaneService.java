package dev.sonara.arcanecombat.service;
import dev.sonara.arcanecombat.network.AbilityStatePayload;
import dev.sonara.arcanecombat.registry.ArcaneItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.SimpleMenuProvider;
import dev.sonara.arcanecombat.client.RuneBeltMenu;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.Comparator;
import java.util.List;

public final class ArcaneService {
    private static final String ROOT="arcanecombat";
    private static final String BELT="belt";
    private static final String COOLDOWN="cooldownUntil";
    private ArcaneService(){}
    private static CompoundTag data(ServerPlayer player){
        CompoundTag persistent=player.getPersistentData();
        if(!persistent.contains(ROOT,Tag.TAG_COMPOUND))persistent.put(ROOT,new CompoundTag());
        return persistent.getCompound(ROOT);
    }
    public static void sync(ServerPlayer player){
        CompoundTag tag=data(player);
        PacketDistributor.sendToPlayer(player,new AbilityStatePayload(tag.getBoolean(BELT),tag.getString("rune0"),tag.getString("rune1"),tag.getString("rune2")));
    }
    public static void equipBelt(ServerPlayer player,InteractionHand hand){
        CompoundTag tag=data(player);
        if(tag.getBoolean(BELT)){player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcanecombat.belt_already_equipped"),true);return;}
        ItemStack held=player.getItemInHand(hand);
        if(!held.is(ArcaneItems.RUNE_BELT.get()))return;
        held.shrink(1);tag.putBoolean(BELT,true);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcanecombat.belt_equipped"),true);
        sync(player);
    }
    public static void unequipBelt(ServerPlayer player){
        CompoundTag tag=data(player);if(!tag.getBoolean(BELT))return;
        tag.putBoolean(BELT,false);
        ItemStack belt=new ItemStack(ArcaneItems.RUNE_BELT.get());
        if(!player.getInventory().add(belt))player.drop(belt,false);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcanecombat.belt_unequipped"),true);
        sync(player);
    }
    public static void equipRune(ServerPlayer player,int slot,String runeId){
        if(slot<0||slot>2||!List.of("ember","frost","gale").contains(runeId))return;
        CompoundTag tag=data(player);if(!tag.getBoolean(BELT))return;
        Item runeItem=ArcaneItems.runeItem(runeId);if(runeItem==null)return;
        String old=tag.getString("rune"+slot);if(old.equals(runeId))return;
        int found=-1;
        for(int i=0;i<player.getInventory().items.size();i++)if(player.getInventory().items.get(i).is(runeItem)){found=i;break;}
        if(found<0){player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcanecombat.rune_missing"),true);return;}
        player.getInventory().items.get(found).shrink(1);
        if(!old.isBlank()){
            Item previous=ArcaneItems.runeItem(old);
            if(previous!=null){ItemStack returned=new ItemStack(previous);if(!player.getInventory().add(returned))player.drop(returned,false);}
        }
        tag.putString("rune"+slot,runeId);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcanecombat.rune_equipped",
                net.minecraft.network.chat.Component.translatable("item.arcanecombat."+runeId+"_rune")),true);
        sync(player);
    }
    public static void openBeltMenu(ServerPlayer player){
        if(!data(player).getBoolean(BELT)){
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcanecombat.need_belt"),true);
            return;
        }
        player.openMenu(new SimpleMenuProvider(
            (id,inventory,owner)->new RuneBeltMenu(id,inventory,owner),
            net.minecraft.network.chat.Component.translatable("screen.arcanecombat.title")
        ));
    }
    public static void cast(ServerPlayer player,int index){
        if(index<0||index>8)return;
        CompoundTag tag=data(player);if(!tag.getBoolean(BELT))return;
        String rune=tag.getString("rune"+(index/3));if(rune.isBlank())return;
        long now=player.level().getGameTime();if(now<tag.getLong(COOLDOWN))return;
        tag.putLong(COOLDOWN,now+10);
        switch(rune){case "ember"->castEmber(player,index%3);case "frost"->castFrost(player,index%3);case "gale"->castGale(player,index%3);}
    }
    private static LivingEntity target(ServerPlayer player,double range){
        Vec3 eye=player.getEyePosition(),look=player.getLookAngle();
        return player.level().getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(range),
            entity->entity!=player&&entity.isAlive()&&!entity.isSpectator()).stream()
            .filter(entity->{Vec3 offset=entity.getEyePosition().subtract(eye);return offset.lengthSqr()<=range*range&&look.dot(offset.normalize())>0.88;})
            .min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
    }
    private static List<LivingEntity> nearby(ServerPlayer player,double radius){
        return player.level().getEntitiesOfClass(LivingEntity.class,player.getBoundingBox().inflate(radius),
                entity->entity!=player&&entity.isAlive()&&!entity.isSpectator());
    }
    private static void castEmber(ServerPlayer p,int a){
        if(a==0){LivingEntity t=target(p,18);if(t!=null){t.hurt(p.damageSources().magic(),6);t.setRemainingFireTicks(80);}}
        else if(a==1){for(LivingEntity t:nearby(p,4.5)){t.hurt(p.damageSources().magic(),5);t.setRemainingFireTicks(60);}}
        else {p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,200,0));p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,100,1));}
    }
    private static void castFrost(ServerPlayer p,int a){
        if(a==0){LivingEntity t=target(p,18);if(t!=null){t.hurt(p.damageSources().magic(),4);t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,2));}}
        else if(a==1){LivingEntity t=target(p,16);if(t!=null){t.hurt(p.damageSources().magic(),2);t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,180,5));t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,120,1));}}
        else {p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,120,0));p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,40,0));}
    }
    private static void castGale(ServerPlayer p,int a){
        if(a==0){p.setDeltaMovement(p.getLookAngle().scale(1.35).add(0,0.22,0));p.hasImpulse=true;p.fallDistance=0;}
        else if(a==1){LivingEntity t=target(p,18);if(t!=null){t.hurt(p.damageSources().magic(),5);t.knockback(1.4,p.getX()-t.getX(),p.getZ()-t.getZ());}}
        else {for(LivingEntity t:nearby(p,5)){t.hurt(p.damageSources().magic(),3);t.knockback(1.8,p.getX()-t.getX(),p.getZ()-t.getZ());}p.addEffect(new MobEffectInstance(MobEffects.JUMP,100,1));}
    }
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event){if(event.getEntity() instanceof ServerPlayer p)sync(p);}
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event){if(event.getEntity() instanceof ServerPlayer p)sync(p);}
    public static void onPlayerClone(PlayerEvent.Clone event){
        CompoundTag old=event.getOriginal().getPersistentData();
        if(old.contains(ROOT,Tag.TAG_COMPOUND))event.getEntity().getPersistentData().put(ROOT,old.getCompound(ROOT).copy());
    }
}
