package dev.sonara.skindeeprestricted.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record RestrictedNamesPayload(List<String> names) implements CustomPacketPayload {
    public static final Type<RestrictedNamesPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath("skindeeprestricted", "restricted_names"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RestrictedNamesPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(512)),
            RestrictedNamesPayload::names,
            RestrictedNamesPayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
