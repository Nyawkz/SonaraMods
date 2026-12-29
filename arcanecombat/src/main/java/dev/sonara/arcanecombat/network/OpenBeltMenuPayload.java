package dev.sonara.arcanecombat.network;

import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenBeltMenuPayload() implements CustomPacketPayload {
    public static final Type<OpenBeltMenuPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID, "open_belt_menu"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBeltMenuPayload> STREAM_CODEC = StreamCodec.unit(new OpenBeltMenuPayload());
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
