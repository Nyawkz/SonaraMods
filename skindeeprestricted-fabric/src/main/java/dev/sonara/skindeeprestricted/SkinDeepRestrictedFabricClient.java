package dev.sonara.skindeeprestricted;

import dev.sonara.skindeeprestricted.network.RestrictedNamesPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class SkinDeepRestrictedFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RestrictedNamesPayload.TYPE, (payload, context) ->
            context.client().execute(() -> RestrictedPlayers.setClientNames(payload.names())));
    }
}
