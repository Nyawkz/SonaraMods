package dev.sonara.bizarre;
import dev.sonara.bizarre.network.NetworkHandler;
import dev.sonara.bizarre.registry.ModCreativeTabs;
import dev.sonara.bizarre.registry.ModEntities;
import dev.sonara.bizarre.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
@Mod(SonarasBizarreAdventure.MOD_ID)
public final class SonarasBizarreAdventure {
 public static final String MOD_ID="sonaras_bizarre_adventure";
 public SonarasBizarreAdventure(IEventBus modEventBus){
  ModItems.ITEMS.register(modEventBus);
  ModEntities.ENTITY_TYPES.register(modEventBus);
  ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
  modEventBus.addListener(NetworkHandler::registerPayloads);
 }
}
