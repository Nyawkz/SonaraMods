package dev.sonara.bizarre.data;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
public final class StandVisibilityCache {
 private static final Map<UUID,String> OWNERS=new HashMap<>();
 private StandVisibilityCache(){}
 public static void set(String playerId,String standId){
  try{UUID id=UUID.fromString(playerId);if(standId==null||standId.isBlank())OWNERS.remove(id);else OWNERS.put(id,standId);}catch(IllegalArgumentException ignored){}
 }
 public static boolean canSeeStands(UUID viewer){return OWNERS.containsKey(viewer);}
}
