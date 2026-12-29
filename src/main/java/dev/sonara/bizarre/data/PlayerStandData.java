package dev.sonara.bizarre.data;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
public final class PlayerStandData {
 private static final String ROOT="SonarasBizarreAdventure",STAND="StandId",SUMMONED="StandSummoned",ABILITY_READY="AbilityReadyAt";
 private PlayerStandData(){}
 private static CompoundTag data(Player p){return p.getPersistentData().getCompound(ROOT);}
 public static String getStand(Player p){return data(p).getString(STAND);}
 public static boolean hasStand(Player p){return !getStand(p).isBlank();}
 public static void setStand(Player p,String id){CompoundTag t=p.getPersistentData().getCompound(ROOT);t.putString(STAND,id);t.putBoolean(SUMMONED,false);p.getPersistentData().put(ROOT,t);}
 public static void clear(Player p){CompoundTag t=p.getPersistentData().getCompound(ROOT);t.remove(STAND);t.putBoolean(SUMMONED,false);p.getPersistentData().put(ROOT,t);}
 public static boolean isSummoned(Player p){return data(p).getBoolean(SUMMONED);}
 public static void setSummoned(Player p,boolean summoned){CompoundTag t=p.getPersistentData().getCompound(ROOT);t.putBoolean(SUMMONED,summoned);p.getPersistentData().put(ROOT,t);}
 public static boolean toggleSummoned(Player p){CompoundTag t=p.getPersistentData().getCompound(ROOT);boolean next=!t.getBoolean(SUMMONED);t.putBoolean(SUMMONED,next);p.getPersistentData().put(ROOT,t);return next;}
 public static long abilityReadyAt(Player p){return data(p).getLong(ABILITY_READY);}
 public static void setAbilityReadyAt(Player p,long time){CompoundTag t=p.getPersistentData().getCompound(ROOT);t.putLong(ABILITY_READY,time);p.getPersistentData().put(ROOT,t);}
}
