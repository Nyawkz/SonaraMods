package dev.sonara.arcanecombat.item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public final class SpellItem extends Item {
 public SpellItem(Properties properties){super(properties);}
 @Override public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player){return true;}
 @Override public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player){return true;}
 @Override public boolean canFitInsideContainerItems(){return false;}
}