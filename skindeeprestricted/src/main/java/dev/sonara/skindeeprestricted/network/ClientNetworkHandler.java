package dev.sonara.skindeeprestricted.network;

import dev.sonara.skindeeprestricted.RestrictedPlayers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;

@EventBusSubscriber(
    modid = "skindeeprestricted",
    value = Dist.CLIENT,
    bus = EventBusSubscriber.Bus.MOD
)
public final class ClientNetworkHandler {
    private ClientNetworkHandler() {}

    @net.neoforged.bus.api.SubscribeEvent
    public static void register(RegisterClientPayloadHandlersEvent event) {
        event.register(RestrictedNamesPayload.TYPE, (payload, context) ->
            context.enqueueWork(() -> RestrictedPlayers.setClientNames(payload.names()))
        );
    }
}
