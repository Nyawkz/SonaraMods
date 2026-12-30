package dev.sonara.skindeeprestricted;

import dev.sonara.skindeeprestricted.network.NetworkHandler;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(SkinDeepRestricted.MOD_ID)
public final class SkinDeepRestricted {
    public static final String MOD_ID = "skindeeprestricted";

    public SkinDeepRestricted(IEventBus modEventBus, ModContainer modContainer) {
        RestrictedPlayers.load();
        modEventBus.addListener(NetworkHandler::register);
    }
}
