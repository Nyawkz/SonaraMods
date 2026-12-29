package dev.sonara.bizarre.network;
import dev.sonara.bizarre.SonarasBizarreAdventure;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
public record UseStandAbilityPayload() implements CustomPacketPayload {
 public static final Type<UseStandAbilityPayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(SonarasBizarreAdventure.MOD_ID,"use_stand_ability"));
 public static final StreamCodec<RegistryFriendlyByteBuf,UseStandAbilityPayload> STREAM_CODEC=StreamCodec.unit(new UseStandAbilityPayload());
 @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
}
