package dev.sonara.arcanecombat;
import dev.sonara.arcanecombat.network.ArcaneNetwork;
import dev.sonara.arcanecombat.registry.ArcaneItems;
import dev.sonara.arcanecombat.registry.ArcaneMenus;
import dev.sonara.arcanecombat.service.ArcaneService;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
@Mod(ArcaneCombat.MOD_ID)
public final class ArcaneCombat {
    public static final String MOD_ID="arcanecombat";
    public ArcaneCombat(IEventBus modBus) {
        ArcaneItems.ITEMS.register(modBus);
        ArcaneItems.CREATIVE_TABS.register(modBus);
        ArcaneMenus.MENUS.register(modBus);
        modBus.addListener(ArcaneNetwork::registerPayloads);
        NeoForge.EVENT_BUS.addListener(ArcaneService::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(ArcaneService::onPlayerClone);
        NeoForge.EVENT_BUS.addListener(ArcaneService::onPlayerRespawn);
    }
}
