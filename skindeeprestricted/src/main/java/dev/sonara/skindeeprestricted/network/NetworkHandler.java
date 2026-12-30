package dev.sonara.skindeeprestricted.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class NetworkHandler {
    private NetworkHandler() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            RestrictedNamesPayload.TYPE,
            RestrictedNamesPayload.STREAM_CODEC
        );
    }
}
