package dev.sonara.bizarre.entity;
import net.minecraft.world.entity.player.Player;
public interface StandBehavior {
 boolean tick(StandEntity stand,Player owner);
}
