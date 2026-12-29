package dev.sonara.bizarre.network;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record ToggleStandPayload() implements CustomPacketPayload {
    public static final Type<ToggleStandPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(SonarasBizarreAdventure.MOD_ID,"toggle_stand"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ToggleStandPayload> STREAM_CODEC=StreamCodec.unit(new ToggleStandPayload());
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
