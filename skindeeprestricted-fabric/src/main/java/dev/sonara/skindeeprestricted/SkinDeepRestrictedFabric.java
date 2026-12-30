package dev.sonara.skindeeprestricted;

import dev.sonara.skindeeprestricted.network.RestrictedNamesPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class SkinDeepRestrictedFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RestrictedPlayers.load();
        PayloadTypeRegistry.playS2C().register(RestrictedNamesPayload.TYPE, RestrictedNamesPayload.STREAM_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            ServerEvents.sync(handler.player));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            ServerEvents.registerCommands(dispatcher));
    }
}
