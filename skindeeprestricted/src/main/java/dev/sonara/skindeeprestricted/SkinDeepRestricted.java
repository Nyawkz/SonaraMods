package dev.sonara.skindeeprestricted;

import dev.sonara.skindeeprestricted.network.NetworkHandler;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLJavaModLoadingContext;
import net.neoforged.neoforge.common.NeoForge;

@Mod(SkinDeepRestricted.MOD_ID)
public final class SkinDeepRestricted {
    public static final String MOD_ID = "skindeeprestricted";

    public SkinDeepRestricted(FMLJavaModLoadingContext context) {
        RestrictedPlayers.load();
        context.getModEventBus().addListener(NetworkHandler::register);
    }
}
