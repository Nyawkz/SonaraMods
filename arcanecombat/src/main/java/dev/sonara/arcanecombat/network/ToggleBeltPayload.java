package dev.sonara.arcanecombat.network;
import dev.sonara.arcanecombat.ArcaneCombat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record ToggleBeltPayload() implements CustomPacketPayload {
    public static final Type<ToggleBeltPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(ArcaneCombat.MOD_ID,"toggle_belt"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ToggleBeltPayload> STREAM_CODEC=StreamCodec.unit(new ToggleBeltPayload());
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
