package dev.sonara.skindeeprestricted.network;

import dev.sonara.skindeeprestricted.RestrictedPlayers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(modid = "skindeeprestricted", value = Dist.CLIENT)
public final class ClientNetworkHandler {
    private ClientNetworkHandler() {}

    @SubscribeEvent
    public static void register(RegisterClientPayloadHandlersEvent event) {
        event.register(RestrictedNamesPayload.TYPE, (payload, context) ->
            context.enqueueWork(() -> RestrictedPlayers.setClientNames(payload.names()))
        );
    }
}
