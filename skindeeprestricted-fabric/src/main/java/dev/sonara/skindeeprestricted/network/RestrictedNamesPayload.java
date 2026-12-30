package dev.sonara.skindeeprestricted.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record RestrictedNamesPayload(List<String> names) implements CustomPacketPayload {
    public static final Type<RestrictedNamesPayload> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("skindeeprestricted", "restricted_names"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RestrictedNamesPayload> STREAM_CODEC =
        StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.names.size());
                for (String name : payload.names) buf.writeUtf(name, 16);
            },
            buf -> {
                int count = buf.readVarInt();
                if (count < 0 || count > 10000) throw new IllegalArgumentException("Invalid restricted nickname count: " + count);
                List<String> names = new ArrayList<>(count);
                for (int i = 0; i < count; i++) names.add(buf.readUtf(16));
                return new RestrictedNamesPayload(List.copyOf(names));
            }
        );

    public RestrictedNamesPayload {
        names = List.copyOf(names);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
