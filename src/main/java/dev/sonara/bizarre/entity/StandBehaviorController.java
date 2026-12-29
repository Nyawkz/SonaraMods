package dev.sonara.bizarre.entity;
import dev.sonara.bizarre.entity.behavior.WhitesnakeBehavior;
import net.minecraft.world.entity.player.Player;
public final class StandBehaviorController {
 private static final StandBehavior WHITESNAKE=new WhitesnakeBehavior();
 private StandBehaviorController(){}
 public static boolean tick(StandEntity stand,Player owner){
  return switch(stand.getStandId()){case "whitesnake"->WHITESNAKE.tick(stand,owner);default->false;};
 }
}
