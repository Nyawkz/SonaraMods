package dev.sonara.bizarre.item;
import dev.sonara.bizarre.service.StandSummonService;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
public final class StandDiskItem extends Item {
 private final String standId;
 public StandDiskItem(String standId,Properties properties){super(properties);this.standId=standId;}
 @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
  ItemStack stack=player.getItemInHand(hand);
  if(!level.isClientSide){
   StandSummonService.install(player,standId);
   if(standId==null)player.displayClientMessage(Component.translatable("message.sba.disk_cleared"),true);
   else player.displayClientMessage(Component.translatable("message.sba.disk_installed",Component.translatable("stand.sba."+standId)),true);
   if(!player.getAbilities().instabuild)stack.shrink(1);
  }
  return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
 }
}
