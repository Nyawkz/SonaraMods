package dev.sonara.bizarre.network;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record StandOwnershipPayload(String playerId,String standId) implements CustomPacketPayload {
 public static final Type<StandOwnershipPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(SonarasBizarreAdventure.MOD_ID,"stand_ownership"));
 public static final StreamCodec<RegistryFriendlyByteBuf,StandOwnershipPayload> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.STRING_UTF8,StandOwnershipPayload::playerId,ByteBufCodecs.STRING_UTF8,StandOwnershipPayload::standId,StandOwnershipPayload::new);
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
