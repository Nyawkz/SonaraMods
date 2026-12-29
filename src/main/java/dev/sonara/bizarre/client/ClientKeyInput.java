package dev.sonara.bizarre.client;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import dev.sonara.bizarre.data.StandVisibilityCache;
import dev.sonara.bizarre.network.ToggleStandPayload;
import dev.sonara.bizarre.network.UseStandAbilityPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;
@EventBusSubscriber(modid=SonarasBizarreAdventure.MOD_ID,bus=EventBusSubscriber.Bus.GAME,value=Dist.CLIENT)
public final class ClientKeyInput {
 private ClientKeyInput(){}
 @SubscribeEvent public static void onClientTick(ClientTickEvent.Post event){
  while(ClientKeybinds.SUMMON_STAND.consumeClick())PacketDistributor.sendToServer(new ToggleStandPayload());
  while(ClientKeybinds.USE_ABILITY.consumeClick())PacketDistributor.sendToServer(new UseStandAbilityPayload());
 }
 @SubscribeEvent public static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event){
  Minecraft mc=Minecraft.getInstance();
  if(mc.player!=null&&StandVisibilityCache.canSeeStands(mc.player.getUUID())&&event.getKeyMapping()==mc.options.keyDrop)event.setCanceled(true);
 }
}
