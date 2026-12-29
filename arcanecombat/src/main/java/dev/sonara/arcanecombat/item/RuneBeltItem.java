package dev.sonara.arcanecombat.item;
import dev.sonara.arcanecombat.service.ArcaneService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
public final class RuneBeltItem extends Item {
    public RuneBeltItem(Properties properties){super(properties);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack held=player.getItemInHand(hand);
        if(!level.isClientSide && player instanceof ServerPlayer serverPlayer) ArcaneService.equipBelt(serverPlayer,hand);
        return InteractionResultHolder.sidedSuccess(held,level.isClientSide());
    }
}
